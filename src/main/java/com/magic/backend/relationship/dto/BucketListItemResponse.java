package com.magic.backend.relationship.dto;

import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BucketListItemResponse {
    private UUID id;
    private UUID relationshipId;
    private String title;
    private String description;
    private String status;
    private OffsetDateTime targetDate;
}
