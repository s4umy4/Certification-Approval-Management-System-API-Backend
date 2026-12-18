package com.example.approval.dto.auth;

import com.example.approval.dto.user.UserResponseDto;

public record LoginResponseDto(
        String accessToken,
        String tokenType,
        long expiresInMs,
        UserResponseDto user) {
}
