package com.trendy.common.application.user.dto;

import jakarta.validation.constraints.Size;

public record UpdateUserCommand(
    @Size(min = 2, max = 50, message = "이름은 2자 이상 50자 이하여야 합니다")
    String name
) {}
