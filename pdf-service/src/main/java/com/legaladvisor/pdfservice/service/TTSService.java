package com.legaladvisor.pdfservice.service;
import org.springframework.stereotype.Service;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Service
public class TTSService {
    public String textToSpeech(String summary, UUID jobId) throws IOException {
        Path dir = Path.of("generated_audio");
        Files.createDirectories(dir);
        Path file = dir.resolve(jobId + ".txt"); // use .mp3 later
        try (FileWriter fw = new FileWriter(file.toFile())) {
            fw.write("Audio content placeholder for: " + summary);
        }
        return file.toAbsolutePath().toString();
    }
}
