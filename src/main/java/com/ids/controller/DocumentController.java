package com.ids.controller;

import com.ids.model.DocumentEntity;
import com.ids.service.DocumentService;
import com.ids.service.StorageService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/documents")
@Validated
public class DocumentController {

    private final StorageService storageService;
    private final DocumentService documentService;

    public DocumentController(StorageService storageService, DocumentService documentService) {
        this.storageService = storageService;
        this.documentService = documentService;
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentEntity> upload(@RequestPart("file") MultipartFile file) throws IOException {
        var path = storageService.store(file);
        var doc = documentService.upload(file.getOriginalFilename(), path.toString());
        // Auto-run pipeline: OCR -> Summarize (includes categorization)
        var ocred = documentService.runOcr(doc.getId());
        var processed = documentService.runSummarize(ocred.getId());
        return ResponseEntity.ok(processed);
    }

    @GetMapping
    public List<DocumentEntity> all() { return documentService.findAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<DocumentEntity> byId(@PathVariable("id") String id) {
        return documentService.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/ocr")
    public ResponseEntity<DocumentEntity> ocr(@PathVariable("id") String id) {
        return ResponseEntity.ok(documentService.runOcr(id));
    }

    @PostMapping("/{id}/summarize")
    public ResponseEntity<DocumentEntity> summarize(@PathVariable("id") String id) {
        return ResponseEntity.ok(documentService.runSummarize(id));
    }
}
