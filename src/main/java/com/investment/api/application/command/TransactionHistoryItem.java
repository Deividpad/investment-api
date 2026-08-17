package com.investment.api.application.command;

import com.investment.api.domain.enums.TransactionType;
import java.math.BigDecimal;
import java.time.Instant;

public record TransactionHistoryItem(
        String transactionId,
        TransactionType type,
        String fundId,
        String fundName,
        BigDecimal amount,
        Instant createdAt,
        String details
) {
}
