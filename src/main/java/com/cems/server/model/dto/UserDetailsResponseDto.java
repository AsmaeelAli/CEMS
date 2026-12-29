package com.cems.server.model.dto;

import com.cems.server.common.Roles;
import com.cems.server.common.UserStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record UserDetailsResponseDto(
        UUID id,
        String name,
        String email,
        String phone,
        Roles role,
        UserStatus status,
        LocalDateTime createdAt,
        AccountResponseDto account
) {
}
