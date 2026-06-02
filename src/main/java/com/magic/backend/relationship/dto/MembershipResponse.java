package com.magic.backend.relationship.dto;

import lombok.*;
import java.time.LocalDateTime;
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
    private LocalDateTime joinedAt;
}
