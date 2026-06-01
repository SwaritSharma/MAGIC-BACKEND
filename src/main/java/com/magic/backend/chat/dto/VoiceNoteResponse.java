package com.magic.backend.chat.dto;

import lombok.*;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VoiceNoteResponse {
    private UUID id;
    private UUID messageId;
    private String audioUrl;
    private Integer durationSeconds;
    private String transcription;
}
