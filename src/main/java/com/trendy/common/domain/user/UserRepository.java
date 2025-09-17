package com.trendy.common.domain.user;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface UserRepository extends ReactiveCrudRepository<User, Long> {
    
    Mono<User> findByEmail(String email);
    
    @Query("SELECT * FROM users WHERE deleted_at IS NULL AND is_active = true")
    Flux<User> findAllActiveUsers();
    
    @Query("SELECT * FROM users WHERE deleted_at IS NULL AND is_active = true AND id = :id")
    Mono<User> findActiveUserById(Long id);
    
    @Query("SELECT * FROM users WHERE deleted_at IS NULL AND email = :email AND is_active = true")
    Mono<User> findActiveUserByEmail(String email);
    
    Mono<Boolean> existsByEmail(String email);
}
