package com.magic.backend.relationship.dto;

import lombok.*;
import java.time.LocalDateTime;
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
    private LocalDateTime createdAt;
    private UUID partnerId;
    private String partnerName;
    private String partnerAvatarUrl;
}
