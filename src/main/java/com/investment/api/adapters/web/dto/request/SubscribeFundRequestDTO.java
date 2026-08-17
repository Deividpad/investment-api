package com.investment.api.adapters.web.dto.request;

import jakarta.validation.constraints.NotBlank;

public record SubscribeFundRequestDTO(
        @NotBlank String clientId,
        @NotBlank String fundId
) {
}
