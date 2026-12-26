package com.cems.server.model.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record TransferRequestDto(
        @NotBlank
        @Pattern(regexp = "^[A-Za-z][A-Za-z0-9]{4,29}$",
                message = "Receiver alias must start with a letter, contain only letters and digits, and be 5 to 30 characters long")
        String receiverAlias,

        @NotNull
        @DecimalMin(value = "0.01", message = "Amount must be at least 0.01")
        @Digits(integer = 17, fraction = 2, message = "Amount can have at most two decimal places")
        BigDecimal amount) {
}
