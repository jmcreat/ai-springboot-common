package com.trendy.common.presentation.user;

import com.trendy.common.application.user.UserService;
import com.trendy.common.application.user.dto.CreateUserCommand;
import com.trendy.common.application.user.dto.UserResponse;
import com.trendy.common.domain.user.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@WebFluxTest(UserController.class)
@ActiveProfiles("test")
class UserControllerTest {
    
    @Autowired
    private WebTestClient webTestClient;
    
    @MockBean
    private UserService userService;
    
    private CreateUserCommand createUserCommand;
    private UserResponse userResponse;
    
    @BeforeEach
    void setUp() {
        createUserCommand = new CreateUserCommand(
            "test@example.com",
            "password123",
            "Test User"
        );
        
        userResponse = new UserResponse(1L, "test@example.com", "Test User", 
                                      UserRole.USER, null, true, null, null);
    }
    
    @Test
    @DisplayName("사용자 생성 API 테스트")
    void createUser() {
        // given
        when(userService.createUser(any(CreateUserCommand.class)))
            .thenReturn(Mono.just(userResponse));
        
        // when & then
        webTestClient.post()
            .uri("/api/v1/users")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(createUserCommand)
            .exchange()
            .expectStatus().isCreated()
            .expectBody()
            .jsonPath("$.success").isEqualTo(true)
            .jsonPath("$.data.email").isEqualTo("test@example.com")
            .jsonPath("$.data.name").isEqualTo("Test User");
    }
    
    @Test
    @DisplayName("사용자 조회 API 테스트")
    @WithMockUser
    void getUser() {
        // given
        when(userService.getUserById(1L)).thenReturn(Mono.just(userResponse));
        
        // when & then
        webTestClient.get()
            .uri("/api/v1/users/1")
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.success").isEqualTo(true)
            .jsonPath("$.data.id").isEqualTo(1)
            .jsonPath("$.data.email").isEqualTo("test@example.com");
    }
    
    @Test
    @DisplayName("잘못된 입력값으로 사용자 생성 실패")
    void createUser_InvalidInput() {
        // given
        CreateUserCommand invalidCommand = new CreateUserCommand("", "", "");
        
        // when & then
        webTestClient.post()
            .uri("/api/v1/users")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(invalidCommand)
            .exchange()
            .expectStatus().isBadRequest();
    }
}
