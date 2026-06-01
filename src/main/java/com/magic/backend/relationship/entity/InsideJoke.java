package com.magic.backend.relationship.entity;

import com.magic.backend.common.entity.AuditEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(name = "inside_jokes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InsideJoke extends AuditEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "relationship_id", nullable = false)
    private Relationship relationship;

    @NotBlank(message = "Punchline is required")
    @Size(max = 255, message = "Punchline must be less than 255 characters")
    @Column(nullable = false)
    private String punchline;

    @Column(columnDefinition = "TEXT")
    private String context;
}
