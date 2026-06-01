package com.magic.backend.relationship.mapper;

import com.magic.backend.relationship.dto.BucketListItemRequest;
import com.magic.backend.relationship.dto.BucketListItemResponse;
import com.magic.backend.relationship.entity.BucketListItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface BucketListMapper {

    @Mapping(source = "relationship.id", target = "relationshipId")
    BucketListItemResponse toResponse(BucketListItem item);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "relationship", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromDto(BucketListItemRequest request, @MappingTarget BucketListItem item);
}
