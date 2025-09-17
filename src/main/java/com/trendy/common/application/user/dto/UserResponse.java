package com.trendy.common.application.user.dto;

import com.trendy.common.domain.user.UserRole;

import java.time.LocalDateTime;

public record UserResponse(
    Long id,
    String email,
    String name,
    UserRole role,
    LocalDateTime lastLoginAt,
    Boolean isActive,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
