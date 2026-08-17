package com.investment.api.adapters.persistence.adapter;

import com.investment.api.adapters.persistence.document.FundSubscriptionDocument;
import com.investment.api.adapters.persistence.mapper.FundSubscriptionRepositoryMapper;
import com.investment.api.adapters.persistence.repository.FundSubscriptionMongoRepository;
import com.investment.api.application.ports.out.FundSubscriptionRepository;
import com.investment.api.domain.enums.SubscriptionStatus;
import com.investment.api.domain.model.FundSubscription;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class FundSubscriptionRepositoryAdapter implements FundSubscriptionRepository {

    private final FundSubscriptionMongoRepository repository;
    private final FundSubscriptionRepositoryMapper mapper = FundSubscriptionRepositoryMapper.INSTANCE;

    public FundSubscriptionRepositoryAdapter(FundSubscriptionMongoRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<FundSubscription> findActiveByClientIdAndFundId(String clientId, String fundId) {
        return repository.findByClientIdAndFundIdAndStatus(clientId, fundId, SubscriptionStatus.ACTIVE)
                .map(mapper::toDomain);
    }

    @Override
    public List<FundSubscription> findByClientIdOrderBySubscribedAtDesc(String clientId) {
        return repository.findByClientIdOrderBySubscribedAtDesc(clientId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public FundSubscription save(FundSubscription subscription) {
        FundSubscriptionDocument saved = repository.save(mapper.toDocument(subscription));
        return mapper.toDomain(saved);
    }
}
