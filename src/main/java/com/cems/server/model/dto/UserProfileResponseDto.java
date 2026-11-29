package com.cems.server.model.dto;

import com.cems.server.common.Roles;

import java.util.UUID;

public record UserProfileResponseDto(
        UUID id,
        String name,
        String email,
        Roles role
){}
