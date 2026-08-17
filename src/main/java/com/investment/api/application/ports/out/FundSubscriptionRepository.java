package com.investment.api.application.ports.out;

import com.investment.api.domain.model.FundSubscription;
import java.util.List;
import java.util.Optional;

public interface FundSubscriptionRepository {

    Optional<FundSubscription> findActiveByClientIdAndFundId(String clientId, String fundId);
    List<FundSubscription> findByClientIdOrderBySubscribedAtDesc(String clientId);
    FundSubscription save(FundSubscription subscription);
}
