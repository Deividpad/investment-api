package com.investment.api.application.result;

import com.investment.api.domain.enums.SubscriptionStatus;
import java.math.BigDecimal;

public record SubscribeFundResult(
        String transactionId,
        String subscriptionId,
        String clientId,
        String fundId,
        String fundName,
        BigDecimal investedAmount,
        BigDecimal clientBalance,
        SubscriptionStatus subscriptionStatus,
        String message
) {
}
