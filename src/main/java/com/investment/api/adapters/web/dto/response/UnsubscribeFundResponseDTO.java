package com.investment.api.adapters.web.dto.response;

import com.investment.api.domain.enums.SubscriptionStatus;

import java.math.BigDecimal;

public record UnsubscribeFundResponseDTO(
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
