package com.trendy.common.infrastructure.util;

import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Component
public class CacheUtil {
    
    private final ReactiveRedisTemplate<String, Object> redisTemplate;
    
    public CacheUtil(ReactiveRedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }
    
    public <T> Mono<Void> set(String key, T value, Duration duration) {
        return redisTemplate.opsForValue()
            .set(key, value, duration)
            .then();
    }
    
    public <T> Mono<T> get(String key, Class<T> clazz) {
        return redisTemplate.opsForValue()
            .get(key)
            .cast(clazz);
    }
    
    public Mono<Boolean> delete(String key) {
        return redisTemplate.delete(key)
            .map(count -> count > 0);
    }
    
    public Mono<Boolean> hasKey(String key) {
        return redisTemplate.hasKey(key);
    }
    
    public Mono<Boolean> expire(String key, Duration duration) {
        return redisTemplate.expire(key, duration);
    }
    
    // 패턴에 매칭되는 키들을 삭제
    public Mono<Long> deleteByPattern(String pattern) {
        return redisTemplate.keys(pattern)
            .collectList()
            .flatMap(keys -> {
                if (keys.isEmpty()) {
                    return Mono.just(0L);
                }
                return redisTemplate.delete(keys.toArray(new String[0]))
                    .map(Long::valueOf);
            });
    }
}
