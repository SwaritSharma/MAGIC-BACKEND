package com.magic.backend.tuffy.voice.dto;

import com.magic.backend.tuffy.voice.entity.VoiceMood;
import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class VoiceChatResponse {
    private String transcript;
    private String tuffyResponse;
    private String audioUrl;
    private VoiceMood detectedMood;
    private VoiceMood responseMood;
    private UUID sessionId;
    private UUID interactionId;
}
