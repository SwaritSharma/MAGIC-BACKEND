package com.magic.backend.relationship.mapper;

import com.magic.backend.relationship.dto.RelationshipActivityResponse;
import com.magic.backend.relationship.entity.RelationshipActivity;
import org.springframework.stereotype.Component;

@Component
public class RelationshipActivityMapper {
    public RelationshipActivityResponse toResponse(RelationshipActivity activity) {
        if (activity == null) {
            return null;
        }
        return RelationshipActivityResponse.builder()
                .id(activity.getId())
                .actorId(activity.getActor().getId())
                .activityType(activity.getActivityType())
                .details(activity.getDetails())
                .createdAt(activity.getCreatedAt())
                .build();
    }
}
