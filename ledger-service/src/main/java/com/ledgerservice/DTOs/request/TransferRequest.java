package com.ledgerservice.DTOs.request;

import java.math.BigDecimal;
import java.util.UUID;

public record TransferRequest(
        UUID fromWalletId,
        UUID toWalletId,
        BigDecimal amount,
        String currency,
        String reference
) {
}
