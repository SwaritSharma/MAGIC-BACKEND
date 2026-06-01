package com.magic.backend.tuffy.entity;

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
@Table(name = "tuffy_messages")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TuffyMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private TuffyConversationSession session;

    @Column(name = "sender_type", nullable = false)
    private String senderType; // "USER" or "TUFFY"

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "context_used", columnDefinition = "JSON")
    private String contextUsed; // Storing the context that Tuffy used to generate this message, for traceability

    @Column(name = "audio_url", length = 1000)
    private String audioUrl; // URL if Voice AI was used

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
