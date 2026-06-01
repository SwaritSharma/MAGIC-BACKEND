package com.magic.backend.tuffy.voice.entity;

import com.magic.backend.common.entity.AuditEntity;
import com.magic.backend.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "voice_preferences")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VoicePreference extends AuditEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "voice_provider", nullable = false)
    @Builder.Default
    private String voiceProvider = "ELEVEN_LABS";

    @Column(name = "voice_name", nullable = false, length = 100)
    @Builder.Default
    private String voiceName = "alloy";

    @Column(name = "speech_speed", nullable = false)
    @Builder.Default
    private double speechSpeed = 1.0;

    @Column(name = "speech_pitch", nullable = false)
    @Builder.Default
    private double speechPitch = 1.0;

    @Column(name = "speech_enabled", nullable = false)
    @Builder.Default
    private boolean speechEnabled = true;
}
