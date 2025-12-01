package com.legaladvisor.pdfservice.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Component
public class OpenAiClient {

    private final WebClient client;
    private final String model;

    public OpenAiClient(
            @Value("${openai.api-key}") String apiKey,
            @Value("${openai.model:gpt-4o-mini}") String model
    ) {
        this.model = model;
        this.client = WebClient.builder()
                .baseUrl("https://api.openai.com/v1")
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .build();
    }

    public Mono<String> chatCompletion(String systemPrompt, String userPrompt) {

        Map<String, Object> body = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userPrompt)
                ),
                "temperature", 0.2
        );

        return client.post()
                .uri("/chat/completions")
                .bodyValue(body)
                .retrieve()

                // IMPORTANT: Convert 429 into a custom exception
                .onStatus(
                        status -> status.value() == 429,
                        response -> Mono.error(new RateLimitException("OpenAI rate limit hit"))
                )
                .onStatus(
                        status -> status.is5xxServerError(),
                        response -> Mono.error(new RuntimeException("OpenAI server error"))
                )

                .bodyToMono(Map.class)

                // Retry ONLY for rate limits
                .retryWhen(
                        Retry.backoff(5, Duration.ofSeconds(2))
                                .maxBackoff(Duration.ofSeconds(30))
                                .filter(throwable -> throwable instanceof RateLimitException)
                )

                .map(resp -> {
                    try {
                        List<Map<String, Object>> choices = (List<Map<String, Object>>) resp.get("choices");
                        if (choices == null || choices.isEmpty()) return "";
                        Map<String, Object> msg = (Map<String, Object>) choices.get(0).get("message");
                        if (msg == null) return "";
                        return (String) msg.get("content");
                    } catch (Exception e) {
                        return "";
                    }
                });
    }

    // Custom exception type for correct retry filtering
    public static class RateLimitException extends RuntimeException {
        public RateLimitException(String msg) {
            super(msg);
        }
    }
}
