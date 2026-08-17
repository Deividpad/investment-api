package com.investment.api.adapters.persistence.repository;

import com.investment.api.adapters.persistence.document.FundSubscriptionDocument;
import com.investment.api.domain.enums.SubscriptionStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface FundSubscriptionMongoRepository extends MongoRepository<FundSubscriptionDocument, String> {

    Optional<FundSubscriptionDocument> findByClientIdAndFundIdAndStatus(String clientId, String fundId, SubscriptionStatus status);

    List<FundSubscriptionDocument> findByClientIdOrderBySubscribedAtDesc(String clientId);
}
