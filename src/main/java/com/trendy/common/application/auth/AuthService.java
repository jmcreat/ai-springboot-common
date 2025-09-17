package com.trendy.common.application.auth;

import com.trendy.common.application.auth.dto.LoginCommand;
import com.trendy.common.application.auth.dto.TokenResponse;
import com.trendy.common.domain.user.User;
import com.trendy.common.domain.user.UserRepository;
import com.trendy.common.infrastructure.exception.BusinessException;
import com.trendy.common.infrastructure.exception.ErrorCode;
import com.trendy.common.infrastructure.security.JwtTokenProvider;
import com.trendy.common.infrastructure.util.CacheUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Service
@Transactional
public class AuthService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final CacheUtil cacheUtil;
    
    private static final String REFRESH_TOKEN_PREFIX = "refresh_token:";
    private static final String BLACKLIST_TOKEN_PREFIX = "blacklist_token:";
    
    public AuthService(UserRepository userRepository,
                      PasswordEncoder passwordEncoder,
                      JwtTokenProvider jwtTokenProvider,
                      CacheUtil cacheUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.cacheUtil = cacheUtil;
    }
    
    public Mono<TokenResponse> login(LoginCommand command) {
        return userRepository.findActiveUserByEmail(command.email())
            .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.INVALID_CREDENTIALS)))
            .flatMap(user -> {
                if (!passwordEncoder.matches(command.password(), user.getPassword())) {
                    return Mono.error(new BusinessException(ErrorCode.INVALID_CREDENTIALS));
                }
                
                if (!user.getIsActive()) {
                    return Mono.error(new BusinessException(ErrorCode.USER_INACTIVE));
                }
                
                return generateTokens(user)
                    .flatMap(tokenResponse -> {
                        user.updateLastLoginAt();
                        return userRepository.save(user)
                            .thenReturn(tokenResponse);
                    });
            });
    }
    
    public Mono<TokenResponse> refreshToken(String refreshToken) {
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            return Mono.error(new BusinessException(ErrorCode.INVALID_TOKEN));
        }
        
        String userEmail = jwtTokenProvider.getUserEmail(refreshToken);
        String cacheKey = REFRESH_TOKEN_PREFIX + userEmail;
        
        return cacheUtil.get(cacheKey, String.class)
            .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.INVALID_TOKEN)))
            .flatMap(cachedToken -> {
                if (!cachedToken.equals(refreshToken)) {
                    return Mono.error(new BusinessException(ErrorCode.INVALID_TOKEN));
                }
                
                return userRepository.findActiveUserByEmail(userEmail)
                    .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.USER_NOT_FOUND)))
                    .flatMap(this::generateTokens);
            });
    }
    
    public Mono<Void> logout(String accessToken) {
        if (!jwtTokenProvider.validateToken(accessToken)) {
            return Mono.error(new BusinessException(ErrorCode.INVALID_TOKEN));
        }
        
        String userEmail = jwtTokenProvider.getUserEmail(accessToken);
        String refreshTokenKey = REFRESH_TOKEN_PREFIX + userEmail;
        String blacklistKey = BLACKLIST_TOKEN_PREFIX + accessToken;
        
        // 리프레시 토큰 삭제 및 액세스 토큰 블랙리스트 추가
        return Mono.when(
            cacheUtil.delete(refreshTokenKey),
            cacheUtil.set(blacklistKey, "blacklisted", Duration.ofHours(24))
        );
    }
    
    private Mono<TokenResponse> generateTokens(User user) {
        String accessToken = jwtTokenProvider.createAccessToken(user.getEmail(), user.getRole().getAuthority());
        String refreshToken = jwtTokenProvider.createRefreshToken(user.getEmail());
        
        // 리프레시 토큰을 Redis에 저장
        String cacheKey = REFRESH_TOKEN_PREFIX + user.getEmail();
        return cacheUtil.set(cacheKey, refreshToken, Duration.ofDays(7))
            .thenReturn(new TokenResponse(accessToken, refreshToken, "Bearer"));
    }
}
