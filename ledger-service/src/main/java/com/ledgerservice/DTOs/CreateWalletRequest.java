package com.ledgerservice.DTOs;

import java.math.BigDecimal;

public record CreateWalletRequest(
        String ownerId,
        String currency,
        BigDecimal initialBalance
) {
}
