package com.cems.server.model.dto;

public record UserStatsDto(
        long active,
        long pending,
        long disabled,
        long registeredToday
) {
}
