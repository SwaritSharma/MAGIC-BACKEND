package com.magic.backend.chat.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TranscriptionUpdateRequest {

    @NotBlank(message = "Transcription is required")
    private String transcription;
}
