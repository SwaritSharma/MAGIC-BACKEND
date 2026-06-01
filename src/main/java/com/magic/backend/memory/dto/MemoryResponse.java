package com.magic.backend.memory.dto;

import com.magic.backend.memory.entity.MemoryType;
import lombok.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemoryResponse {
    private UUID id;
    private UUID relationshipId;
    private UUID createdById;
    private String title;
    private String caption;
    private String description;
    private LocalDate memoryDate;
    private boolean isFavorite;
    private String location;
    private MemoryType type;
    private String emotionalSummary;
    private Integer memoryImportanceScore;
    private boolean aiProcessed;
    private LocalDate anniversaryReminderDate;
    private Set<String> tags;
    private List<MemoryAttachmentResponse> attachments;
    private com.magic.backend.music.dto.SongResponse song;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
