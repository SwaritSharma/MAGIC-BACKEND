package com.magic.backend.chat.dto;

import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConversationResponse {
    private UUID id;
    private UUID relationshipId;
    private String type;
    private OffsetDateTime createdAt;
}
