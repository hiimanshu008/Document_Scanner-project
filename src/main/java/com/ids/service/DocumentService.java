package com.ids.service;

import com.ids.model.DocumentEntity;

import java.util.List;
import java.util.Optional;

public interface DocumentService {
    DocumentEntity upload(String fileName, String filePath);
    Optional<DocumentEntity> findById(String id);
    List<DocumentEntity> findAll();
    DocumentEntity runOcr(String id);
    DocumentEntity runSummarize(String id);
}
