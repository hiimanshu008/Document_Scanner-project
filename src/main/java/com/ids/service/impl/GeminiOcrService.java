package com.ids.service.impl;

import com.ids.client.GeminiClient;
import com.ids.service.OcrService;
import org.apache.commons.io.FileUtils;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Base64;

@Service
public class GeminiOcrService implements OcrService {

    private final GeminiClient geminiClient;

    public GeminiOcrService(GeminiClient geminiClient) {
        this.geminiClient = geminiClient;
    }

    @Override
    public String extractText(String imagePath) {
        try {
            byte[] bytes = FileUtils.readFileToByteArray(new File(imagePath));
            String base64 = Base64.getEncoder().encodeToString(bytes);
            String mimeType = Files.probeContentType(Paths.get(imagePath));
            if (mimeType == null || mimeType.isBlank()) {
                String lower = imagePath.toLowerCase();
                if (lower.endsWith(".pdf")) mimeType = "application/pdf";
                else if (lower.endsWith(".png")) mimeType = "image/png";
                else if (lower.endsWith(".webp")) mimeType = "image/webp";
                else if (lower.endsWith(".gif")) mimeType = "image/gif";
                else mimeType = "image/jpeg";
            }
            return geminiClient.ocrImageBase64(base64, mimeType).block();
        } catch (Exception e) {
            throw new RuntimeException("OCR failed: " + e.getMessage(), e);
        }
    }
}
