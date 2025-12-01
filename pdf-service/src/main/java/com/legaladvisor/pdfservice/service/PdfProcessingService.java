package com.legaladvisor.pdfservice.service;
import com.legaladvisor.pdfservice.ai.OpenAiClient;
import com.legaladvisor.pdfservice.entity.PdfJob;
import com.legaladvisor.pdfservice.feign.QueriesClient;
import com.legaladvisor.pdfservice.repository.PdfJobRepository;
import com.legaladvisor.pdfservice.storage.StorageService;
import com.legaladvisor.pdfservice.tts.TtsService;
import com.legaladvisor.pdfservice.util.PdfExtractor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Mono;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;



@Service

public class PdfProcessingService {

    private final PdfJobRepository repo;
    private final StorageService storage;
    private final OpenAiClient openAi;
    private final TtsService tts;
    private final QueriesClient queriesClient; // Feign client to notify queries-service (optional)

    public PdfProcessingService(PdfJobRepository repo, StorageService storage, OpenAiClient openAi, TtsService tts, QueriesClient queriesClient) {
        this.repo = repo;
        this.storage = storage;
        this.openAi = openAi;
        this.tts = tts;
        this.queriesClient = queriesClient;
    }

    @Transactional
    public PdfJob createJobAndUpload(Long complaintId, MultipartFile file) throws Exception {

        PdfJob job = PdfJob.builder()
                .complaintId(complaintId)
                .originalFileName(file.getOriginalFilename())
                .status("QUEUED")
                .createdAt(OffsetDateTime.now())
                .updatedAt(OffsetDateTime.now())
                .build();

        repo.save(job);

        String objectName = job.getId().toString() + "/" + file.getOriginalFilename();
        String url = storage.upload(null, objectName, file.getInputStream(), file.getSize(), file.getContentType());
        job.setStoragePath(url);
        job.setUpdatedAt(OffsetDateTime.now());
        repo.save(job);

        processJobAsync(job.getId(), file.getBytes());
        return job;
    }

    @Async("taskExecutor")
    public void processJobAsync(UUID jobId, byte[] fileBytes){
        try {
            PdfJob job = repo.findById(jobId).orElseThrow();
            job.setStatus("PROCESSING");
            job.setUpdatedAt(OffsetDateTime.now());
            repo.save(job);

            // 1) extract text
            try (InputStream in = new ByteArrayInputStream(fileBytes)) {
                String text = PdfExtractor.extractText(in);
                job.setExtractedText(text);
                repo.save(job);

                // 2) call OpenAI (structured prompts)
                String system = "You are a legal assistant specialized in summarizing documents. Provide very clear outputs.";
                String userPrompt = buildPromptForAllSummaries(text);
                String aiOutput = openAi.chatCompletion(system, userPrompt).block(); // blocking for simplicity

                // We will ask the model to give JSON with keys: short, long, keyPoints (array), risk
                // Parse naive: split by markers (or ask model to wrap a JSON in triple backticks)
                // Simpler: instruct model to return JSON in the prompt
                // For robustness you should parse JSON; here we assume aiOutput is JSON string
                // Example: { "short":"...", "long":"...", "keyPoints": ["a","b"], "risk":"..." }

                // naive parse (in real code use Jackson)
                com.fasterxml.jackson.databind.ObjectMapper om = new com.fasterxml.jackson.databind.ObjectMapper();
                try {
                    var node = om.readTree(aiOutput);
                    job.setSummaryShort(node.path("short").asText(""));
                    job.setSummaryLong(node.path("long").asText(""));
                    job.setKeyPoints(node.path("keyPoints").toString());
                    job.setRiskAssessment(node.path("risk").asText(""));
                } catch (Exception ex) {
                    // fallback: place entire output into long summary
                    job.setSummaryLong(aiOutput);
                }

                repo.save(job);

                // 3) TTS generation of short summary
                if (job.getSummaryShort() != null && !job.getSummaryShort().isBlank()) {
                    byte[] audio = tts.synthesize(job.getSummaryShort());
                    String audioName = job.getId() + "/summary.mp3";
                    String audioUrl = storage.upload(null, audioName, new ByteArrayInputStream(audio), audio.length, "audio/mpeg");
                    job.setAudioPath(audioUrl);
                    repo.save(job);
                }

                job.setStatus("COMPLETED");
                job.setUpdatedAt(OffsetDateTime.now());
                repo.save(job);

                // 4) Notify queries-service (optional)
                if (queriesClient != null) {
                    try {
                        queriesClient.updatePdfJobId(
                                job.getComplaintId(), // Long ✔
                                Map.of(
                                        "jobId", job.getId().toString(),
                                        "status", "COMPLETED"
                                )
                        );
                    } catch (Exception e) {
                        // log but don't fail
                        System.err.println("Failed to notify queries: " + e.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            var j = repo.findById(jobId);
            j.ifPresent(job -> {
                job.setStatus("FAILED");
                job.setUpdatedAt(OffsetDateTime.now());
                repo.save(job);
            });
        }
    }

    private String buildPromptForAllSummaries(String extractedText) {
        // ask model to return JSON only; ensures easy parsing
        String prompt = """
        Please analyze the following legal document text and return a single valid JSON object ONLY (no explanation) with keys:
        - short: one-sentence summary (<=30 words)
        - long: 3-5 paragraph detailed summary
        - keyPoints: array of 6 bullet points with the important facts/clauses
        - risk: short paragraph describing top 3 legal risks in plain language

        DocumentStart:
        """ + extractedText + "\nDocumentEnd:\n\nReturn only JSON.";
        return prompt;
    }

}
