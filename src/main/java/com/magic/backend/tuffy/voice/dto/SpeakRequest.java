package com.magic.backend.tuffy.voice.dto;

import lombok.Data;
import java.util.UUID;

@Data
public class SpeakRequest {
    private String text;
    private UUID relationshipId;
    private String voiceProfile;
}
