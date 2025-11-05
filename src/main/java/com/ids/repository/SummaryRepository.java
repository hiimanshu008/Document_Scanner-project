package com.ids.repository;

import com.ids.model.SummaryEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface SummaryRepository extends MongoRepository<SummaryEntity, String> {
    List<SummaryEntity> findByDocumentId(String documentId);
}
