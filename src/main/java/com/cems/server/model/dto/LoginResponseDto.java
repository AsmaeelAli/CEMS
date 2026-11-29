package com.cems.server.model.dto;

public record LoginResponseDto(String token, String type, long expiresInMs) {
}
