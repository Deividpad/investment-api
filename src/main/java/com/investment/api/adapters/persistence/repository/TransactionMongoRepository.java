package com.investment.api.adapters.persistence.repository;

import com.investment.api.adapters.persistence.document.TransactionDocument;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface TransactionMongoRepository extends MongoRepository<TransactionDocument, String> {
    List<TransactionDocument> findByClientIdOrderByCreatedAtDesc(String clientId);
}
