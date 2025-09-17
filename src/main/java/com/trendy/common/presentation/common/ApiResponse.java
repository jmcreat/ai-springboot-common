package com.trendy.common.presentation.common;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(
    boolean success,
    T data,
    String errorCode,
    String message,
    LocalDateTime timestamp
) {
    
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, data, null, null, LocalDateTime.now());
    }
    
    public static ApiResponse<Void> successVoid() {
        return new ApiResponse<>(true, null, null, null, LocalDateTime.now());
    }
    
    public static <T> ApiResponse<T> error(String errorCode, String message) {
        return new ApiResponse<>(false, null, errorCode, message, LocalDateTime.now());
    }
}
