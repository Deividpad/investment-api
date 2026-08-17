package com.investment.api.adapters.persistence.repository;

import com.investment.api.adapters.persistence.document.InvestmentFundDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface InvestmentFundMongoRepository extends MongoRepository<InvestmentFundDocument, String> {
}
