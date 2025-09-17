package com.trendy.common.infrastructure.monitoring;

import com.trendy.common.presentation.common.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/health")
public class HealthCheckController {
    
    private final DatabaseClient databaseClient;
    private final ReactiveRedisTemplate<String, Object> redisTemplate;
    
    public HealthCheckController(DatabaseClient databaseClient,
                               ReactiveRedisTemplate<String, Object> redisTemplate) {
        this.databaseClient = databaseClient;
        this.redisTemplate = redisTemplate;
    }
    
    @GetMapping
    public Mono<ApiResponse<Map<String, Object>>> health() {
        return Mono.zip(
            checkDatabase(),
            checkRedis()
        ).map(tuple -> {
            Map<String, Object> health = new HashMap<>();
            health.put("status", "UP");
            health.put("timestamp", LocalDateTime.now());
            health.put("database", tuple.getT1());
            health.put("redis", tuple.getT2());
            
            return ApiResponse.success(health);
        }).onErrorReturn(ApiResponse.success(Map.of(
            "status", "DOWN",
            "timestamp", LocalDateTime.now()
        )));
    }
    
    private Mono<Map<String, String>> checkDatabase() {
        return databaseClient.sql("SELECT 1")
            .fetch()
            .first()
            .map(result -> Map.of("status", "UP"))
            .onErrorReturn(Map.of("status", "DOWN"));
    }
    
    private Mono<Map<String, String>> checkRedis() {
        return redisTemplate.opsForValue()
            .set("health:check", "ok")
            .then(redisTemplate.opsForValue().get("health:check"))
            .map(result -> Map.of("status", "UP"))
            .onErrorReturn(Map.of("status", "DOWN"));
    }
}
