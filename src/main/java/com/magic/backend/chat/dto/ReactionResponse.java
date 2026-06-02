package com.magic.backend.chat.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReactionResponse {
    private UUID id;
    private UUID messageId;
    private UUID userId;
    private String reactionEmoji;
    private LocalDateTime createdAt;
}
