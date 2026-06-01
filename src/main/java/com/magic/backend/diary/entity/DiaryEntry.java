package com.magic.backend.diary.entity;

import com.magic.backend.common.entity.AuditEntity;
import com.magic.backend.music.entity.Song;
import com.magic.backend.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "diary_entries")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiaryEntry extends AuditEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private Mood mood;

    @Column(length = 255)
    private String tags; // Comma-separated representation of tags

    @Column(name = "is_favorite", nullable = false)
    private boolean isFavorite;

    @Column(name = "entry_date", nullable = false)
    private LocalDate entryDate;

    // Tuffy AI-ready Bounded Context Enhancements
    @Column(name = "mood_intensity")
    private Integer moodIntensity;

    @Column(name = "ai_processed", nullable = false)
    private boolean aiProcessed;

    @Column(name = "emotional_summary", columnDefinition = "TEXT")
    private String emotionalSummary;

    // Module 6: Optional linked song (Music Context)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "song_id")
    private Song song;
}
