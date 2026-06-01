package com.magic.backend.diary.dto;

import com.magic.backend.diary.entity.Mood;
import lombok.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiaryEntryResponse {
    private UUID id;
    private UUID authorId;
    private String content;
    private Mood mood;
    private List<String> tags;
    private boolean isFavorite;
    private LocalDate entryDate;
    private Integer moodIntensity;
    private boolean aiProcessed;
    private String emotionalSummary;
    private com.magic.backend.music.dto.SongResponse song;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
