package com.investment.api.application.command;

import com.investment.api.domain.enums.NotificationChannel;

import java.math.BigDecimal;

public record CreateClientCommand(
        String fullName,
        String email,
        String phoneNumber,
        BigDecimal initialBalance,
        NotificationChannel notificationChannel
) {
}
