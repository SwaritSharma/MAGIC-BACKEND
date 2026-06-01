package com.magic.backend.user.mapper;

import com.magic.backend.user.dto.UpdateProfileRequest;
import com.magic.backend.user.dto.UserProfileResponse;
import com.magic.backend.user.entity.UserProfile;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface UserProfileMapper {

    @Mapping(source = "user.id", target = "userId")
    UserProfileResponse toResponse(UserProfile userProfile);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromDto(UpdateProfileRequest request, @MappingTarget UserProfile userProfile);
}
