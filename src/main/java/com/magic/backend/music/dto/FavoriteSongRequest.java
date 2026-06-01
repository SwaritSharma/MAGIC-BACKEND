package com.magic.backend.music.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FavoriteSongRequest {

    @NotNull(message = "Relationship ID is required")
    private UUID relationshipId;

    @NotBlank(message = "Spotify track ID is required")
    private String spotifyTrackId;

    @Size(max = 500, message = "Note must not exceed 500 characters")
    private String note;
}
