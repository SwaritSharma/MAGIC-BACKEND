package com.magic.backend.memory.dto;

import com.magic.backend.memory.entity.MemoryType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemoryUpdateRequest {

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
    private String spotifyTrackId;
    private Set<String> tags;
    private List<MemoryAttachmentRequest> attachments;
}
