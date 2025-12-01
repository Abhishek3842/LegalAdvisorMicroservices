package com.legaladvisor.pdfservice.service;

import com.legaladvisor.pdfservice.entity.DocumentJob;
import com.legaladvisor.pdfservice.repository.DocumentRepository;
import lombok.RequiredArgsConstructor;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentProcessingService {
    private final DocumentRepository repo;
    private final SummarizerService summarizerService;
    private final TTSService ttsService;
    @Async
    public void processAsync(UUID jobId, byte[] fileBytes) {
        try {
            DocumentJob job = repo.findById(jobId).orElseThrow();

            job.setStatus("PROCESSING");
            repo.save(job);

            // Load PDF from memory instead of deleted temp file
            PDDocument doc = PDDocument.load(new ByteArrayInputStream(fileBytes));
            String text = new PDFTextStripper().getText(doc);
            doc.close();

            job.setExtractedText(text);

            String summary = summarizerService.summarize(text);
            job.setSummaryText(summary);

            String audioPath = ttsService.textToSpeech(summary, jobId);
            job.setAudioUrl(audioPath);

            job.setStatus("COMPLETED");
            repo.save(job);

        } catch (Exception e) {
            e.printStackTrace();
            DocumentJob job = repo.findById(jobId).orElseThrow();
            job.setStatus("FAILED");
            repo.save(job);
        }
    }


}
