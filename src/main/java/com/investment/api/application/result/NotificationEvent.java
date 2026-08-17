package com.investment.api.application.result;

import com.investment.api.domain.enums.NotificationChannel;

import java.math.BigDecimal;

public record NotificationEvent(
        String clientId,
        String clientEmail,
        String clientPhone,
        NotificationChannel notificationChannel,
        String fundId,
        String fundName,
        BigDecimal amount
) {

}