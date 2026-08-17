package com.investment.api.adapters.web.dto.response;

import com.investment.api.domain.enums.SubscriptionStatus;
import java.math.BigDecimal;

public record SubscribeFundResponseDTO(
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