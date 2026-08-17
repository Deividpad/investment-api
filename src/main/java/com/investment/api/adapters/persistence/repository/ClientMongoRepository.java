package com.investment.api.adapters.persistence.repository;

import com.investment.api.adapters.persistence.document.ClientDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ClientMongoRepository extends MongoRepository<ClientDocument, String> {
    boolean existsByEmail(String email);
}