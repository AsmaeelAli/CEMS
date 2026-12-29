package com.cems.server.model.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record TransferReceiptDto(
        UUID id,
        String fromAlias,
        String toAlias,
        BigDecimal amount,
        BigDecimal fee,
        String currency,
        LocalDateTime createdAt) {
}
