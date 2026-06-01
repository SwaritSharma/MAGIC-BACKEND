package com.magic.backend.memory.dto;

import com.magic.backend.memory.entity.MemoryType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemoryCreateRequest {

    @NotNull(message = "Relationship ID is required")
    private UUID relationshipId;

    @NotBlank(message = "Title is required")
    private String title;

    private String caption;
    private String description;

    @NotNull(message = "Memory Date is required")
    private LocalDate memoryDate;

    private boolean isFavorite;
    private String location;
    private MemoryType type;
    private Integer memoryImportanceScore;
    private LocalDate anniversaryReminderDate;
    private Set<String> tags;
    private List<MemoryAttachmentRequest> attachments;
    private String spotifyTrackId;
}
