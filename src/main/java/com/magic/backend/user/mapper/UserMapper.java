package com.magic.backend.user.mapper;

import com.magic.backend.auth.dto.RegisterResponse;
import com.magic.backend.user.entity.User;
import com.magic.backend.user.entity.UserProfile;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.email", target = "email")
    @Mapping(source = "profile.displayName", target = "displayName")
    RegisterResponse toRegisterResponse(User user, UserProfile profile);
}
