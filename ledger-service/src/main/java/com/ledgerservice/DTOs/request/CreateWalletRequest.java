package com.ledgerservice.DTOs.request;

import java.math.BigDecimal;

public record CreateWalletRequest(
        String ownerId,
        String currency,
        BigDecimal initialBalance
) {
}
