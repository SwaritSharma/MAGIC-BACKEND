package com.magic.backend.entities;

import com.magic.backend.relationship.entity.Relationship;
import com.magic.backend.user.entity.User;
import jakarta.persistence.*;


import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "tuffy_facts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TuffyFact {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_user_id")
    private User ownerUser; // Nullable if scope is SHARED

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "relationship_id")
    private Relationship relationship; // Nullable if scope is PRIVATE

    @Column(nullable = false)
    private String subject;

    @Column(nullable = false)
    private String attribute;

    @Column(name = "fact_value", nullable = false, columnDefinition = "TEXT")
    private String factValue;

    @Builder.Default
    private Double confidence = 1.0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FactScope scope;


    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = OffsetDateTime.now();
        updatedAt = OffsetDateTime.now();
        validateScope();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = OffsetDateTime.now();
        validateScope();
    }

    private void validateScope() {
        if (scope == FactScope.PRIVATE) {
            if (ownerUser == null || relationship != null) {
                throw new IllegalStateException("Private facts must have an owner User and NO Relationship association.");
            }
        } else if (scope == FactScope.SHARED) {
            if (relationship == null || ownerUser != null) {
                throw new IllegalStateException("Shared facts must have a Relationship association and NO owner User.");
            }
        }
    }
}
