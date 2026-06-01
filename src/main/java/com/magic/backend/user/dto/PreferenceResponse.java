package com.magic.backend.user.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PreferenceResponse {
    private String theme;
    private String language;
    private Boolean voiceActive;
    private String tuffyVoiceType;
}
