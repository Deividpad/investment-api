package com.investment.api.application.result;

import com.investment.api.domain.enums.SubscriptionStatus;

import java.math.BigDecimal;

public record UnsubscribeFundResult(
        String transactionId,
        String subscriptionId,
        String clientId,
        String fundId,
        String fundName,
        BigDecimal clientBalance,
        SubscriptionStatus subscriptionStatus,
        String message
) {
}
