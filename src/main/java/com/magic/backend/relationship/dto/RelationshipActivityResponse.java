package com.magic.backend.relationship.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class RelationshipActivityResponse {
    private UUID id;
    private UUID actorId;
    private String activityType;
    private String details;
    private LocalDateTime createdAt;
}
