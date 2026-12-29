package com.fxservice.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record QuoteResponse(
        UUID quoteId,
        String fromCurrency,
        String toCurrency,
        BigDecimal rate,
        BigDecimal sourceAmount,
        BigDecimal targetAmount,
        Instant expiresAt
) {
}
