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
@Table(name = "tuffy_facts")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TuffyFact {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "relationship_id", nullable = false)
    private Relationship relationship;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String fact;

    @Enumerated(EnumType.STRING)
    @Column(name = "fact_type", nullable = false)
    private TuffyFactType factType;

    @Column(nullable = false)
    @Builder.Default
    private Double confidence = 1.0;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_type", nullable = false)
    private TuffyFactSourceType sourceType;

    @Column(name = "source_reference_id")
    private UUID sourceReferenceId;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
