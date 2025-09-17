package com.trendy.common.application.user;

import com.trendy.common.application.user.dto.CreateUserCommand;
import com.trendy.common.application.user.dto.UserResponse;
import com.trendy.common.domain.user.User;
import com.trendy.common.domain.user.UserRepository;
import com.trendy.common.domain.user.UserRole;
import com.trendy.common.infrastructure.exception.BusinessException;
import com.trendy.common.infrastructure.exception.ErrorCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private PasswordEncoder passwordEncoder;
    
    @Mock
    private UserMapper userMapper;
    
    @InjectMocks
    private UserService userService;
    
    private CreateUserCommand createUserCommand;
    private User user;
    private UserResponse userResponse;
    
    @BeforeEach
    void setUp() {
        createUserCommand = new CreateUserCommand(
            "test@example.com",
            "password123",
            "Test User"
        );
        
        user = new User("test@example.com", "encodedPassword", "Test User", UserRole.USER);
        userResponse = new UserResponse(1L, "test@example.com", "Test User", 
                                      UserRole.USER, null, true, null, null);
    }
    
    @Test
    @DisplayName("사용자 생성 성공")
    void createUser_Success() {
        // given
        when(userRepository.existsByEmail(anyString())).thenReturn(Mono.just(false));
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(Mono.just(user));
        when(userMapper.toResponse(any(User.class))).thenReturn(userResponse);
        
        // when & then
        StepVerifier.create(userService.createUser(createUserCommand))
            .expectNext(userResponse)
            .verifyComplete();
    }
    
    @Test
    @DisplayName("중복 이메일로 사용자 생성 실패")
    void createUser_DuplicateEmail() {
        // given
        when(userRepository.existsByEmail(anyString())).thenReturn(Mono.just(true));
        
        // when & then
        StepVerifier.create(userService.createUser(createUserCommand))
            .expectErrorMatches(throwable -> 
                throwable instanceof BusinessException &&
                ((BusinessException) throwable).getErrorCode() == ErrorCode.DUPLICATE_EMAIL)
            .verify();
    }
    
    @Test
    @DisplayName("사용자 조회 성공")
    void getUserById_Success() {
        // given
        when(userRepository.findActiveUserById(1L)).thenReturn(Mono.just(user));
        when(userMapper.toResponse(any(User.class))).thenReturn(userResponse);
        
        // when & then
        StepVerifier.create(userService.getUserById(1L))
            .expectNext(userResponse)
            .verifyComplete();
    }
    
    @Test
    @DisplayName("존재하지 않는 사용자 조회 실패")
    void getUserById_NotFound() {
        // given
        when(userRepository.findActiveUserById(1L)).thenReturn(Mono.empty());
        
        // when & then
        StepVerifier.create(userService.getUserById(1L))
            .expectErrorMatches(throwable -> 
                throwable instanceof BusinessException &&
                ((BusinessException) throwable).getErrorCode() == ErrorCode.USER_NOT_FOUND)
            .verify();
    }
}
