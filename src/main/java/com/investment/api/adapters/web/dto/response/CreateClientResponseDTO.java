package com.investment.api.adapters.web.dto.response;

import com.investment.api.domain.enums.NotificationChannel;
import java.math.BigDecimal;

public record CreateClientResponseDTO(
        String clientId,
        String fullName,
        String email,
        String phoneNumber,
        BigDecimal initialBalance,
        NotificationChannel notificationChannel,
        String message
) {
}
