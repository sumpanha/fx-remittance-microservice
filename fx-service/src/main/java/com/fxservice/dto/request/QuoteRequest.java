package com.fxservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record QuoteRequest(
        @NotBlank
        String fromCurrency,
        @NotBlank
        String toCurrency,
        @Positive
        BigDecimal amount
) {
}
