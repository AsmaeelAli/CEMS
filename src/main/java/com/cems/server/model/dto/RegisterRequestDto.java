package com.cems.server.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public record RegisterRequestDto(

        @Schema(example = "Asmaaeel Ali")
        @NotBlank(message = "name is required")
        @Pattern(regexp = "^\\p{L}[\\p{L} '\\-]*\\p{L}{1,18}\\p{L}$", message = "name must contain only letters, spaces, hyphens or apostrophes")
        String name,

        @Schema(example = "0791234567")
        @NotBlank(message = "phone is required")
        @Pattern(regexp = "^(\\+962|0)7[789]\\d{7}$", message = "phone must be a valid Jordanian mobile number")
        String phone,

        @Schema(example = "asmaeel@tazkara.com")
        @NotBlank(message = "email is required")
        @Email
        @Size(max = 50)
        String email,

        @Schema(example = "Pass123123")
        @Size(min = 8, max = 72, message = "password must contain at least 8 characters")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$", message = "password must contain at least one letter and one digit")
        String password
) {
}
