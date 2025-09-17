package com.trendy.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.server.WebFilter;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;

@Configuration
public class LoggingConfig {
    
    @Bean
    public WebFilter loggingFilter() {
        return (exchange, chain) -> {
            String requestId = UUID.randomUUID().toString();
            String method = exchange.getRequest().getMethod().toString();
            String path = exchange.getRequest().getPath().toString();
            String userAgent = exchange.getRequest().getHeaders().getFirst("User-Agent");
            String clientIp = getClientIp(exchange);
            
            // 요청 시작 시간
            long startTime = System.currentTimeMillis();
            
            // MDC에 요청 ID 추가 (로그 추적용)
            return chain.filter(exchange)
                .doOnSuccess(aVoid -> {
                    long duration = System.currentTimeMillis() - startTime;
                    int statusCode = exchange.getResponse().getStatusCode() != null ? 
                        exchange.getResponse().getStatusCode().value() : 0;
                    
                    System.out.println(String.format(
                        "[%s] %s %s - %d - %dms - IP: %s - UA: %s - RequestId: %s",
                        LocalDateTime.now(),
                        method,
                        path,
                        statusCode,
                        duration,
                        clientIp,
                        userAgent,
                        requestId
                    ));
                })
                .doOnError(throwable -> {
                    long duration = System.currentTimeMillis() - startTime;
                    System.err.println(String.format(
                        "[%s] %s %s - ERROR - %dms - %s - RequestId: %s",
                        LocalDateTime.now(),
                        method,
                        path,
                        duration,
                        throwable.getMessage(),
                        requestId
                    ));
                });
        };
    }
    
    private String getClientIp(org.springframework.web.server.ServerWebExchange exchange) {
        String xForwardedFor = exchange.getRequest().getHeaders().getFirst("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = exchange.getRequest().getHeaders().getFirst("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        return exchange.getRequest().getRemoteAddress() != null ? 
            exchange.getRequest().getRemoteAddress().getAddress().getHostAddress() : "unknown";
    }
}
