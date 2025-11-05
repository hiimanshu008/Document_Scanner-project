package com.ids.service.impl;

import com.ids.client.GeminiClient;
import com.ids.service.SummarizationService;
import org.springframework.stereotype.Service;

@Service
public class GeminiSummarizationService implements SummarizationService {

    private final GeminiClient geminiClient;

    public GeminiSummarizationService(GeminiClient geminiClient) {
        this.geminiClient = geminiClient;
    }

    @Override
    public String summarize(String text) {
        try {
            return geminiClient.summarizeText(text).block();
        } catch (Exception e) {
            throw new RuntimeException("Summarization failed: " + e.getMessage(), e);
        }
    }
}
