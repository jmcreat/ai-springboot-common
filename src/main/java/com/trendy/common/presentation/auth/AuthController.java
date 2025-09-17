package com.trendy.common.presentation.auth;

import com.trendy.common.application.auth.AuthService;
import com.trendy.common.application.auth.dto.LoginCommand;
import com.trendy.common.application.auth.dto.TokenResponse;
import com.trendy.common.presentation.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Auth", description = "인증 관리 API")
public class AuthController {
    
    private final AuthService authService;
    
    public AuthController(AuthService authService) {
        this.authService = authService;
    }
    
    @PostMapping("/login")
    @Operation(summary = "로그인", description = "이메일과 비밀번호로 로그인합니다")
    public Mono<ApiResponse<TokenResponse>> login(@Valid @RequestBody LoginCommand command) {
        return authService.login(command)
            .map(ApiResponse::success);
    }
    
    @PostMapping("/refresh")
    @Operation(summary = "토큰 갱신", description = "리프레시 토큰으로 액세스 토큰을 갱신합니다")
    public Mono<ApiResponse<TokenResponse>> refresh(@RequestHeader("Authorization") String refreshToken) {
        return authService.refreshToken(refreshToken.replace("Bearer ", ""))
            .map(ApiResponse::success);
    }
    
    @PostMapping("/logout")
    @Operation(summary = "로그아웃", description = "현재 사용자를 로그아웃합니다")
    public Mono<ApiResponse<Void>> logout(@RequestHeader("Authorization") String accessToken) {
        return authService.logout(accessToken.replace("Bearer ", ""))
            .then(Mono.just(ApiResponse.successVoid()));
    }
}
