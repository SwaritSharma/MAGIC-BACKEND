package com.magic.backend.relationship.dto;

import lombok.*;
import java.time.LocalDateTime;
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
    private LocalDateTime targetDate;
}
