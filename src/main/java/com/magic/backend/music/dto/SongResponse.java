package com.magic.backend.music.dto;

import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Internal Song response — returned from local cache after Spotify data has been persisted.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SongResponse {
    private UUID id;
    private String spotifyId;
    private String title;
    private String artistName;
    private String artistSpotifyId;
    private String albumName;
    private String albumSpotifyId;
    private String coverArtUrl;
    private String previewUrl;
    private Integer durationMs;
    private Integer releaseYear;
    private Integer popularity;
    private String genres;
    private OffsetDateTime createdAt;
}
