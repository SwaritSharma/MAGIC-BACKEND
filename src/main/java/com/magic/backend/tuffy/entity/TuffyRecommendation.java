package com.magic.backend.tuffy.entity;

import com.magic.backend.relationship.entity.Relationship;
import com.magic.backend.user.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "tuffy_recommendations")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TuffyRecommendation {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "relationship_id", nullable = false)
    private Relationship relationship;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "recommendation_type", nullable = false)
    private String recommendationType;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "action_url", length = 1000)
    private String actionUrl;

    @Column(name = "is_dismissed", nullable = false)
    @Builder.Default
    private boolean isDismissed = false;

    @Column(name = "is_completed", nullable = false)
    @Builder.Default
    private boolean isCompleted = false;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
