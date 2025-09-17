package com.trendy.common.presentation.user;

import com.trendy.common.application.user.UserService;
import com.trendy.common.application.user.dto.CreateUserCommand;
import com.trendy.common.application.user.dto.UpdateUserCommand;
import com.trendy.common.application.user.dto.UserResponse;
import com.trendy.common.presentation.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "User", description = "사용자 관리 API")
public class UserController {
    
    private final UserService userService;
    
    public UserController(UserService userService) {
        this.userService = userService;
    }
    
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "사용자 생성", description = "새로운 사용자를 생성합니다")
    public Mono<ApiResponse<UserResponse>> createUser(@Valid @RequestBody CreateUserCommand command) {
        return userService.createUser(command)
            .map(ApiResponse::success);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "사용자 조회", description = "ID로 사용자를 조회합니다")
    public Mono<ApiResponse<UserResponse>> getUser(
            @Parameter(description = "사용자 ID") @PathVariable Long id) {
        return userService.getUserById(id)
            .map(ApiResponse::success);
    }
    
    @GetMapping
    @Operation(summary = "전체 사용자 조회", description = "활성화된 모든 사용자를 조회합니다")
    public Mono<ApiResponse<Flux<UserResponse>>> getAllUsers() {
        return Mono.just(ApiResponse.success(userService.getAllActiveUsers()));
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "사용자 정보 수정", description = "사용자 정보를 수정합니다")
    public Mono<ApiResponse<UserResponse>> updateUser(
            @Parameter(description = "사용자 ID") @PathVariable Long id,
            @Valid @RequestBody UpdateUserCommand command) {
        return userService.updateUser(id, command)
            .map(ApiResponse::success);
    }
    
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "사용자 삭제", description = "사용자를 소프트 삭제합니다")
    public Mono<ApiResponse<Void>> deleteUser(
            @Parameter(description = "사용자 ID") @PathVariable Long id) {
        return userService.deleteUser(id)
            .then(Mono.just(ApiResponse.successVoid()));
    }
    
    @PatchMapping("/{id}/deactivate")
    @Operation(summary = "사용자 비활성화", description = "사용자를 비활성화합니다")
    public Mono<ApiResponse<Void>> deactivateUser(
            @Parameter(description = "사용자 ID") @PathVariable Long id) {
        return userService.deactivateUser(id)
            .then(Mono.just(ApiResponse.successVoid()));
    }
}
