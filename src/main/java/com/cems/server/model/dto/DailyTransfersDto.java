package com.cems.server.model.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

// One day's transfers: how many, and their total amount, and the fees the site earned
public record DailyTransfersDto(
        LocalDate day,
        Long count,
        BigDecimal amount,
        BigDecimal fees
) {
}
