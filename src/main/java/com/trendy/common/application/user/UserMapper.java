package com.trendy.common.application.user;

import com.trendy.common.application.user.dto.UpdateUserCommand;
import com.trendy.common.application.user.dto.UserResponse;
import com.trendy.common.domain.user.User;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface UserMapper {
    
    UserResponse toResponse(User user);
    
    User updateUser(@MappingTarget User user, UpdateUserCommand command);
}
