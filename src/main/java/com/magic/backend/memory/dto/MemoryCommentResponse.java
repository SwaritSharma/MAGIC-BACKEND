package com.magic.backend.memory.dto;

import lombok.*;
import java.time.LocalDateTime;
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
    private LocalDateTime editedAt;
    private LocalDateTime createdAt;
}
