package com.magic.backend.music.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddTrackRequest {

    @NotBlank(message = "Spotify track ID is required")
    private String spotifyTrackId;
}
