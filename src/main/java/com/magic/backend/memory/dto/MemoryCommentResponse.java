package com.magic.backend.memory.dto;

import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemoryCommentResponse {
    private UUID id;
    private UUID memoryId;
    private UUID authorId;
    private String content;
    private boolean edited;
    private OffsetDateTime editedAt;
    private OffsetDateTime createdAt;
}
