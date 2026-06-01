package com.magic.backend.user.mapper;

import com.magic.backend.user.dto.PreferenceResponse;
import com.magic.backend.user.dto.UpdatePreferenceRequest;
import com.magic.backend.user.entity.UserPreference;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface UserPreferenceMapper {

    PreferenceResponse toResponse(UserPreference userPreference);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromDto(UpdatePreferenceRequest request, @MappingTarget UserPreference userPreference);
}
