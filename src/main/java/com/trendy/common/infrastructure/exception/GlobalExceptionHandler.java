package com.trendy.common.infrastructure.exception;

import com.trendy.common.presentation.common.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.MethodNotAllowedException;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    
    @ExceptionHandler(BusinessException.class)
    public Mono<ResponseEntity<ApiResponse<Void>>> handleBusinessException(BusinessException e) {
        log.warn("Business exception occurred: {}", e.getMessage());
        ErrorCode errorCode = e.getErrorCode();
        return Mono.just(ResponseEntity
            .status(errorCode.getHttpStatus())
            .body(ApiResponse.error(errorCode.getCode(), e.getMessage())));
    }
    
    @ExceptionHandler(WebExchangeBindException.class)
    public Mono<ResponseEntity<ApiResponse<Void>>> handleBindException(WebExchangeBindException e) {
        log.warn("Validation error occurred: {}", e.getMessage());
        String errorMessage = e.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(error -> error.getField() + ": " + error.getDefaultMessage())
            .collect(Collectors.joining(", "));
            
        return Mono.just(ResponseEntity
            .badRequest()
            .body(ApiResponse.error(ErrorCode.INVALID_INPUT_VALUE.getCode(), errorMessage)));
    }
    
    @ExceptionHandler(MethodNotAllowedException.class)
    public Mono<ResponseEntity<ApiResponse<Void>>> handleMethodNotAllowedException(MethodNotAllowedException e) {
        log.warn("Method not allowed: {}", e.getMessage());
        return Mono.just(ResponseEntity
            .status(ErrorCode.METHOD_NOT_ALLOWED.getHttpStatus())
            .body(ApiResponse.error(ErrorCode.METHOD_NOT_ALLOWED.getCode(), 
                                  ErrorCode.METHOD_NOT_ALLOWED.getMessage())));
    }
    
    @ExceptionHandler(ServerWebInputException.class)
    public Mono<ResponseEntity<ApiResponse<Void>>> handleServerWebInputException(ServerWebInputException e) {
        log.warn("Invalid input: {}", e.getMessage());
        return Mono.just(ResponseEntity
            .badRequest()
            .body(ApiResponse.error(ErrorCode.INVALID_INPUT_VALUE.getCode(), 
                                  ErrorCode.INVALID_INPUT_VALUE.getMessage())));
    }
    
    @ExceptionHandler(Exception.class)
    public Mono<ResponseEntity<ApiResponse<Void>>> handleException(Exception e) {
        log.error("Unexpected error occurred", e);
        return Mono.just(ResponseEntity
            .internalServerError()
            .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), 
                                  ErrorCode.INTERNAL_SERVER_ERROR.getMessage())));
    }
}
