package com.magic.backend.memory.entity;

import com.magic.backend.common.entity.AuditEntity;
import com.magic.backend.music.entity.Song;
import com.magic.backend.relationship.entity.Relationship;
import com.magic.backend.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "memories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Memory extends AuditEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "relationship_id", nullable = false)
    private Relationship relationship;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_id", nullable = false)
    private User createdBy;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(length = 255)
    private String caption;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "memory_date", nullable = false)
    private LocalDate memoryDate;

    @Column(name = "is_favorite", nullable = false)
    private boolean isFavorite;

    @Column(length = 255)
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    @Builder.Default
    private MemoryType type = MemoryType.MEMORY;

    // Proactive Tuffy AI columns
    @Column(name = "emotional_summary", columnDefinition = "TEXT")
    private String emotionalSummary;

    @Column(name = "memory_importance_score")
    @Builder.Default
    private Integer memoryImportanceScore = 5;

    @Column(name = "ai_processed", nullable = false)
    private boolean aiProcessed;

    // Optional anniversary alert date
    @Column(name = "anniversary_reminder_date")
    private LocalDate anniversaryReminderDate;

    // Module 6: Optional linked song (Music Context)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "song_id")
    private Song song;

    // Simplified tag collection mapping
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "memory_tags", joinColumns = @JoinColumn(name = "memory_id"))
    @Column(name = "tag")
    @Builder.Default
    private Set<String> tags = new HashSet<>();

    @OneToMany(mappedBy = "memory", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<MemoryComment> comments = new ArrayList<>();

    @OneToMany(mappedBy = "memory", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<MemoryAttachment> attachments = new ArrayList<>();
}
