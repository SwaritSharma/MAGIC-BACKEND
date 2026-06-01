package com.magic.backend.music.entity;

import com.magic.backend.common.entity.AuditEntity;
import com.magic.backend.relationship.entity.Relationship;
import com.magic.backend.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

/**
 * A relationship-scoped shared playlist.
 * Both partners in a relationship have equal access to all playlists.
 */
@Entity
@Table(name = "playlists")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Playlist extends AuditEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "relationship_id", nullable = false)
    private Relationship relationship;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_id", nullable = false)
    private User createdBy;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "cover_emoji", length = 10)
    private String coverEmoji;

    @Column(name = "is_favorite", nullable = false)
    @Builder.Default
    private boolean isFavorite = false;

    @Column(name = "ai_generated", nullable = false)
    @Builder.Default
    private boolean aiGenerated = false;

    @Column(name = "playlist_category", length = 50)
    private String playlistCategory;
}
