package com.magic.backend.user.entity;

import com.magic.backend.common.entity.AuditEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(name = "user_preferences")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPreference extends AuditEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Size(max = 50, message = "Theme must be less than 50 characters")
    @Builder.Default
    private String theme = "dark";

    @Size(max = 10, message = "Language must be less than 10 characters")
    @Builder.Default
    private String language = "en";

    @Column(name = "voice_active")
    @Builder.Default
    private Boolean voiceActive = true;

    @Size(max = 50, message = "Tuffy voice type must be less than 50 characters")
    @Column(name = "tuffy_voice_type")
    @Builder.Default
    private String tuffyVoiceType = "default_warm";

    @Size(max = 50, message = "Preferred response length must be less than 50 characters")
    @Column(name = "preferred_response_length")
    @Builder.Default
    private String preferredResponseLength = "MEDIUM";

    @Size(max = 50, message = "Communication style must be less than 50 characters")
    @Column(name = "communication_style")
    @Builder.Default
    private String communicationStyle = "FRIENDLY";

    @Column(name = "proactive_suggestions_enabled")
    @Builder.Default
    private Boolean proactiveSuggestionsEnabled = true;

    @Column(name = "memory_reminders_enabled")
    @Builder.Default
    private Boolean memoryRemindersEnabled = true;

    @Column(name = "diary_reminders_enabled")
    @Builder.Default
    private Boolean diaryRemindersEnabled = true;

    @Column(name = "tuffy_notifications_enabled")
    @Builder.Default
    private Boolean tuffyNotificationsEnabled = true;
}
