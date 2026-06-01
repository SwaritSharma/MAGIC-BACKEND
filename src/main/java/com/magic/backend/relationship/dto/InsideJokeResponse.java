package com.magic.backend.relationship.dto;

import lombok.*;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InsideJokeResponse {
    private UUID id;
    private UUID relationshipId;
    private String punchline;
    private String context;
}
