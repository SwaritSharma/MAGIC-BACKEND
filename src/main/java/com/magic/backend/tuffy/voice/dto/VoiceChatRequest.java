package com.magic.backend.tuffy.voice.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;
import java.util.UUID;

@Data
public class VoiceChatRequest {
    private UUID relationshipId;
    private MultipartFile audioData;
    private String language = "en";
    private String format = "webm";
}
