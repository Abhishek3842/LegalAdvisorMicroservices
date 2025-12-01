package com.legaladvisor.pdfservice.service;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.stream.Collectors;

@Service
public class SummarizerService {
    public String summarize(String text) {
        if (text == null || text.isBlank()) return "No content found.";

        String[] sentences = text.split("\\.");
        return Arrays.stream(sentences)
                .limit(3)
                .collect(Collectors.joining(". ")) + ".";
    }
}
