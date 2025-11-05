package com.ids.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.ClientResponse;
import reactor.core.publisher.Mono;

import java.util.Map;

@Component
public class GeminiClient {

    private final WebClient webClient;

    @Value("${gemini.api.key:}")
    private String apiKey;

    @Value("${gemini.vision.model:gemini-1.5-flash}")
    private String visionModel;

    @Value("${gemini.text.model:gemini-1.5-pro}")
    private String textModel;

    public GeminiClient(WebClient geminiWebClient) {
        this.webClient = geminiWebClient;
    }

    public Mono<String> ocrImageBase64(String base64Image, String mimeType) {
        // Minimal REST call to Google Generative Language API for Vision
        String path = "/v1beta/models/" + visionModel + ":generateContent";
        Map<String, Object> payload = Map.of(
                "contents", new Object[]{
                        Map.of("parts", new Object[]{
                                Map.of("inline_data", Map.of(
                                        "mime_type", mimeType,
                                        "data", base64Image
                                ))
                        })
                }
        );
        return webClient.post()
                .uri(uriBuilder -> uriBuilder
                        .path(path)
                        .queryParam("key", apiKey)
                        .build())
                .contentType(MediaType.APPLICATION_JSON)
                .body(BodyInserters.fromValue(payload))
                .retrieve()
                .onStatus(status -> status.isError(), this::readError)
                .bodyToMono(Map.class)
                .map(this::extractTextFromResponse);
    }

    public Mono<String> summarizeText(String text) {
        String path = "/v1beta/models/" + textModel + ":generateContent";
        Map<String, Object> payload = Map.of(
                "generationConfig", Map.of(
                        "response_mime_type", "application/json"
                ),
                "contents", new Object[]{
                        Map.of("parts", new Object[]{
                                Map.of("text", String.join("\n",
                                        "You are a strict JSON generator.",
                                        "Return ONLY a compact JSON object with exactly these keys: summary, category.",
                                        "- summary: brief 2-4 sentence summary",
                                        "- category: one of [invoice, resume, report, letter, receipt, other]",
                                        "No extra text, no code fences.",
                                        "",
                                        text
                                ))
                        })
                }
        );
        return webClient.post()
                .uri(uriBuilder -> uriBuilder
                        .path(path)
                        .queryParam("key", apiKey)
                        .build())
                .contentType(MediaType.APPLICATION_JSON)
                .body(BodyInserters.fromValue(payload))
                .retrieve()
                .onStatus(status -> status.isError(), this::readError)
                .bodyToMono(Map.class)
                .map(this::extractTextFromResponse);
    }

    private Mono<? extends Throwable> readError(ClientResponse response) {
        return response.bodyToMono(String.class)
                .defaultIfEmpty("<no body>")
                .flatMap(body -> Mono.error(new RuntimeException(
                        "Gemini API error: " + response.statusCode() + " - " + body)));
    }

    @SuppressWarnings("unchecked")
    private String extractTextFromResponse(Map<String, Object> resp) {
        try {
            var candidates = (java.util.List<Map<String, Object>>) resp.get("candidates");
            if (candidates == null || candidates.isEmpty()) return "";
            var content = (Map<String, Object>) candidates.get(0).get("content");
            if (content == null) return "";
            var parts = (java.util.List<Map<String, Object>>) content.get("parts");
            if (parts == null || parts.isEmpty()) return "";
            Object text = parts.get(0).get("text");
            return text == null ? "" : text.toString();
        } catch (Exception e) {
            return resp.toString();
        }
    }
}
