package com.ids.service.impl;

import com.ids.model.DocumentEntity;
import com.ids.repository.DocumentRepository;
import com.ids.service.DocumentService;
import com.ids.service.OcrService;
import com.ids.service.SummarizationService;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Optional;

@Service
public class DocumentServiceImpl implements DocumentService {

    private final DocumentRepository documentRepository;
    private final OcrService ocrService;
    private final SummarizationService summarizationService;

    public DocumentServiceImpl(DocumentRepository documentRepository, OcrService ocrService, SummarizationService summarizationService) {
        this.documentRepository = documentRepository;
        this.ocrService = ocrService;
        this.summarizationService = summarizationService;
    }

    @Override
    public DocumentEntity upload(String fileName, String filePath) {
        DocumentEntity doc = new DocumentEntity();
        doc.setFileName(fileName);
        doc.setFilePath(filePath);
        doc.setStatus("uploaded");
        return documentRepository.save(doc);
    }

    @Override
    public Optional<DocumentEntity> findById(String id) { return documentRepository.findById(id); }

    @Override
    public List<DocumentEntity> findAll() { return documentRepository.findAll(); }

    @Override
    public DocumentEntity runOcr(String id) {
        DocumentEntity doc = documentRepository.findById(id).orElseThrow();
        doc.setStatus("processing");
        documentRepository.save(doc);
        String text = ocrService.extractText(doc.getFilePath());
        doc.setRawText(text);
        doc.setStatus("completed");
        return documentRepository.save(doc);
    }

    @Override
    public DocumentEntity runSummarize(String id) {
        DocumentEntity doc = documentRepository.findById(id).orElseThrow();
        String result = summarizationService.summarize(doc.getRawText() == null ? "" : doc.getRawText());
        String summaryText = result;
        String category = null;
        try {
            JsonNode node = new ObjectMapper().readTree(result);
            if (node.has("summary")) summaryText = node.get("summary").asText("");
            if (node.has("category")) category = node.get("category").asText(null);
        } catch (Exception ignored) { }
        doc.setSummary(summaryText);
        if (category != null && !category.isBlank()) {
            doc.setCategory(category);
        }
        return documentRepository.save(doc);
    }
}
