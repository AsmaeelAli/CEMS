package com.cems.server.model.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record AccountResponseDto(
        UUID id,
        String alias,
        BigDecimal balance,
        String currency,
        LocalDateTime createdAt
) {
}
