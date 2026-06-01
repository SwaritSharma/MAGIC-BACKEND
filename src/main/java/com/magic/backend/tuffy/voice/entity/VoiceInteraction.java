package com.magic.backend.tuffy.voice.entity;

import com.magic.backend.common.entity.AuditEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "voice_interactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VoiceInteraction extends AuditEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private VoiceSession session;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_message_id", nullable = false)
    private VoiceMessage userMessage;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tuffy_message_id", nullable = false)
    private VoiceMessage tuffyMessage;

    @Enumerated(EnumType.STRING)
    @Column(name = "detected_mood")
    private VoiceMood detectedMood;

    @Enumerated(EnumType.STRING)
    @Column(name = "response_mood")
    private VoiceMood responseMood;
}
