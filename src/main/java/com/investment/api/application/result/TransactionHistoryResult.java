package com.investment.api.application.result;

import com.investment.api.domain.enums.NotificationChannel;
import com.investment.api.domain.enums.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionHistoryResult(
        String transactionId,
        TransactionType type,
        String fundId,
        String fundName,
        BigDecimal amount,
        Instant date,
        String details
) {
}
