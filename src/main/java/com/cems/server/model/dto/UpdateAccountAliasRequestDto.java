package com.cems.server.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UpdateAccountAliasRequestDto(
        @NotBlank
        @Pattern(
                regexp = "^[A-Za-z][A-Za-z0-9]{4,29}$",
                message = "Alias must start with a letter, contain only letters and digits (no spaces), and be 5 to 30 characters long")
        String alias) {
}