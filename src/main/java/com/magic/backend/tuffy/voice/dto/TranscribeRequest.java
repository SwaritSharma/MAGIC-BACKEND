package com.magic.backend.tuffy.voice.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class TranscribeRequest {
    private MultipartFile audioData;
    private String language = "en";
    private String format = "webm";
}
