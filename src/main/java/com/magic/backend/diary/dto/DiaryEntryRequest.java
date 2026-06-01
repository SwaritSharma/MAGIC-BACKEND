package com.magic.backend.diary.dto;

import com.magic.backend.diary.entity.Mood;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiaryEntryRequest {

    @NotBlank(message = "Content is required")
    private String content;

    private String spotifyTrackId;

    @NotNull(message = "Mood is required")
    private Mood mood;

    private List<String> tags;

    private boolean isFavorite;

    @NotNull(message = "Entry date is required")
    private LocalDate entryDate;

    @Min(value = 1, message = "Intensity must be at least 1")
    @Max(value = 10, message = "Intensity must be at most 10")
    private Integer moodIntensity;
}
