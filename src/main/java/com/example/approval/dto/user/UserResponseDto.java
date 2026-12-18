package com.example.approval.dto.user;

import com.example.approval.model.enums.Role;
import java.time.Instant;

public record UserResponseDto(
        String id,
        String name,
        String email,
        Role role,
        Instant createdAt) {
}
