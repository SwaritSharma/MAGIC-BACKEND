package com.magic.backend.chat.dto;

import com.magic.backend.chat.entity.ConversationType;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConversationCreateRequest {

    @NotNull(message = "Relationship ID is required")
    private UUID relationshipId;

    @Builder.Default
    private ConversationType type = ConversationType.DIRECT;
}
