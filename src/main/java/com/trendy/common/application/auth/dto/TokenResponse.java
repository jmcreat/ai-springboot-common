package com.trendy.common.application.auth.dto;

public record TokenResponse(
    String accessToken,
    String refreshToken,
    String tokenType
) {}
