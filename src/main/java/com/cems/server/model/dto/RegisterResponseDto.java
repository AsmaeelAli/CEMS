package com.cems.server.model.dto;

import java.time.LocalDateTime;

public record RegisterResponseDto(
        String name,
        String email,
        LocalDateTime createdAt
) {}
