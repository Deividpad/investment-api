package com.investment.api.application.result;

import com.investment.api.domain.enums.NotificationChannel;
import java.math.BigDecimal;

public record CreateClientResult(
        String clientId,
        String fullName,
        String email,
        String phoneNumber,
        BigDecimal initialBalance,
        NotificationChannel notificationChannel,
        String message
) {
}
