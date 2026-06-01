package com.magic.backend.relationship.dto;

import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RelationshipResponse {
    private UUID id;
    private String name;
    private String status;
    private OffsetDateTime createdAt;
}
