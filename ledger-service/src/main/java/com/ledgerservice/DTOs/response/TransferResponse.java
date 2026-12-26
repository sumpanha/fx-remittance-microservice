package com.ledgerservice.DTOs.response;

import java.math.BigDecimal;
import java.util.UUID;

public record TransferResponse(
        UUID transferId,
        String status,
        BigDecimal fromBalanceAfter,
        BigDecimal toBalanceAfter
) {
}
