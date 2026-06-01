package com.magic.backend.music.entity;

import com.magic.backend.common.entity.BaseEntity;
import com.magic.backend.relationship.entity.Relationship;
import com.magic.backend.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;

/**
 * A couple's shared song favorite.
 * Relationship-scoped: both partners can see and manage favorites.
 * Unique constraint prevents the same song being favorited twice by the couple.
 */
@Entity
@Table(
    name = "favorite_songs",
    uniqueConstraints = @UniqueConstraint(columnNames = {"relationship_id", "song_id"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FavoriteSong extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "relationship_id", nullable = false)
    private Relationship relationship;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "song_id", nullable = false)
    private Song song;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "added_by_id", nullable = false)
    private User addedBy;

    /** Optional personal note about the song (e.g. "our first dance song 💃") */
    @Column(name = "note", length = 500)
    private String note;

    @Column(name = "emotional_reason", length = 500)
    private String emotionalReason;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private OffsetDateTime createdAt = OffsetDateTime.now();
}
