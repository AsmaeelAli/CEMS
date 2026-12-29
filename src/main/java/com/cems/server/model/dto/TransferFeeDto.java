package com.cems.server.model.dto;

import java.math.BigDecimal;

// total is what the sender pays: the amount plus the fee
public record TransferFeeDto(
        BigDecimal amount,
        BigDecimal fee,
        BigDecimal total
) {
}
