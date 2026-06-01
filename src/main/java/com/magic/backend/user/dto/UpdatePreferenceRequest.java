package com.magic.backend.user.dto;

import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdatePreferenceRequest {

    @Size(max = 50, message = "Theme must be less than 50 characters")
    private String theme;

    @Size(max = 10, message = "Language must be less than 10 characters")
    private String language;

    private Boolean voiceActive;

    @Size(max = 50, message = "Tuffy voice type must be less than 50 characters")
    private String tuffyVoiceType;
}
