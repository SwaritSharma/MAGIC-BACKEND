package com.magic.backend.relationship.mapper;

import com.magic.backend.relationship.dto.InsideJokeRequest;
import com.magic.backend.relationship.dto.InsideJokeResponse;
import com.magic.backend.relationship.entity.InsideJoke;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface InsideJokeMapper {

    @Mapping(source = "relationship.id", target = "relationshipId")
    InsideJokeResponse toResponse(InsideJoke joke);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "relationship", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromDto(InsideJokeRequest request, @MappingTarget InsideJoke joke);
}
