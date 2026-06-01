package com.magic.backend.diary.dto;

import com.magic.backend.diary.entity.Mood;
import lombok.*;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiaryCalendarResponse {
    private UUID id;
    private LocalDate entryDate;
    private Mood mood;
    private Integer moodIntensity;
}
