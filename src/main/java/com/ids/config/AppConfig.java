package com.ids.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class AppConfig {

    @Value("${gemini.api.base:https://generativelanguage.googleapis.com}")
    private String geminiBase;

    @Bean
    public WebClient geminiWebClient(WebClient.Builder builder) {
        // increase buffer for large OCR payloads
        ExchangeStrategies strategies = ExchangeStrategies.builder()
                .codecs(c -> c.defaultCodecs().maxInMemorySize(16 * 1024 * 1024))
                .build();
        return builder
                .baseUrl(geminiBase)
                .exchangeStrategies(strategies)
                .build();
    }
}
