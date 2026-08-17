package com.investment.api.adapters.web.dto.response;

import com.investment.api.domain.enums.TransactionType;
import java.math.BigDecimal;
import java.time.Instant;

public record TransactionHistoryResponseDTO(
        String transactionId,
        TransactionType type,
        String fundId,
        String fundName,
        BigDecimal amount,
        Instant date,
        String details
) {
}
