package com.magic.backend.relationship.dto;

import lombok.*;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TimelineEventResponse {
    private UUID id;
    private UUID relationshipId;
    private String title;
    private String description;
    private LocalDate eventDate;
    private String category;
}
