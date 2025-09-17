package com.trendy.common.application.user;

import com.trendy.common.application.user.dto.CreateUserCommand;
import com.trendy.common.application.user.dto.UpdateUserCommand;
import com.trendy.common.application.user.dto.UserResponse;
import com.trendy.common.domain.user.User;
import com.trendy.common.domain.user.UserRepository;
import com.trendy.common.domain.user.UserRole;
import com.trendy.common.infrastructure.exception.BusinessException;
import com.trendy.common.infrastructure.exception.ErrorCode;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@Transactional
public class UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    
    public UserService(UserRepository userRepository, 
                      PasswordEncoder passwordEncoder,
                      UserMapper userMapper) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userMapper = userMapper;
    }
    
    public Mono<UserResponse> createUser(CreateUserCommand command) {
        return userRepository.existsByEmail(command.email())
            .flatMap(exists -> {
                if (exists) {
                    return Mono.error(new BusinessException(ErrorCode.DUPLICATE_EMAIL));
                }
                
                User user = new User(
                    command.email(),
                    passwordEncoder.encode(command.password()),
                    command.name(),
                    UserRole.USER
                );
                
                return userRepository.save(user)
                    .map(userMapper::toResponse);
            });
    }
    
    @Transactional(readOnly = true)
    public Mono<UserResponse> getUserById(Long id) {
        return userRepository.findActiveUserById(id)
            .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.USER_NOT_FOUND)))
            .map(userMapper::toResponse);
    }
    
    @Transactional(readOnly = true)
    public Mono<UserResponse> getUserByEmail(String email) {
        return userRepository.findActiveUserByEmail(email)
            .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.USER_NOT_FOUND)))
            .map(userMapper::toResponse);
    }
    
    @Transactional(readOnly = true)
    public Flux<UserResponse> getAllActiveUsers() {
        return userRepository.findAllActiveUsers()
            .map(userMapper::toResponse);
    }
    
    public Mono<UserResponse> updateUser(Long id, UpdateUserCommand command) {
        return userRepository.findActiveUserById(id)
            .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.USER_NOT_FOUND)))
            .flatMap(user -> {
                User updatedUser = userMapper.updateUser(user, command);
                return userRepository.save(updatedUser);
            })
            .map(userMapper::toResponse);
    }
    
    public Mono<Void> deleteUser(Long id) {
        return userRepository.findActiveUserById(id)
            .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.USER_NOT_FOUND)))
            .flatMap(user -> {
                user.delete();
                return userRepository.save(user);
            })
            .then();
    }
    
    public Mono<Void> deactivateUser(Long id) {
        return userRepository.findActiveUserById(id)
            .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.USER_NOT_FOUND)))
            .flatMap(user -> {
                user.deactivate();
                return userRepository.save(user);
            })
            .then();
    }
}
