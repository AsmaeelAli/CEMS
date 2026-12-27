package com.cems.server.model.dto;

import com.cems.server.common.UserStatus;
import com.cems.server.model.entity.UserEntity;

import java.time.LocalDateTime;
import java.util.UUID;

public record UserSummaryResponse(
        UUID id,
        String name,
        String email,
        LocalDateTime createdAt,
        UserStatus status) {

    public static UserSummaryResponse from(UserEntity user) {
        return new UserSummaryResponse(
                user.getId(), user.getName(), user.getEmail(), user.getCreatedAt(), user.getStatus());
    }
}