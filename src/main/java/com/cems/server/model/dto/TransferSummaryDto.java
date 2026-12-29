package com.cems.server.model.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

// senderAlias can be null: an account can send money before it has an alias
public record TransferSummaryDto(
        UUID id,
        String senderName,
        String senderAlias,
        String receiverName,
        String receiverAlias,
        BigDecimal amount,
        BigDecimal fee,
        String currency,
        LocalDateTime createdAt
) {
}
