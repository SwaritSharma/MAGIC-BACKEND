package com.magic.backend.relationship.dto;

import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MembershipResponse {
    private UUID id;
    private UUID relationshipId;
    private UUID userId;
    private String role;
    private OffsetDateTime joinedAt;
}
