package com.investment.api.adapters.web.dto.request;

import com.investment.api.domain.enums.NotificationChannel;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateClientRequestDTO(
        @NotBlank String fullName,
        @NotBlank @Email String email,
        @NotBlank String phoneNumber,
        @NotNull BigDecimal initialBalance,
        @NotNull NotificationChannel notificationChannel
) {
}