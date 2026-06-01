package com.magic.backend.tuffy.voice.entity;

import com.magic.backend.common.entity.AuditEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "voice_messages")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VoiceMessage extends AuditEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private VoiceSession session;

    @Column(nullable = false)
    private String speaker; // USER or TUFFY

    @Column(columnDefinition = "TEXT")
    private String transcript;

    @Column(name = "audio_url", length = 1000)
    private String audioUrl;

    @Column(name = "duration_seconds", nullable = false)
    @Builder.Default
    private int durationSeconds = 0;
}
