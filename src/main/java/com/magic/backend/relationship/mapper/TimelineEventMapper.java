package com.magic.backend.relationship.mapper;

import com.magic.backend.relationship.dto.TimelineEventRequest;
import com.magic.backend.relationship.dto.TimelineEventResponse;
import com.magic.backend.relationship.entity.TimelineEvent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface TimelineEventMapper {

    @Mapping(source = "relationship.id", target = "relationshipId")
    TimelineEventResponse toResponse(TimelineEvent event);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "relationship", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromDto(TimelineEventRequest request, @MappingTarget TimelineEvent event);
}
