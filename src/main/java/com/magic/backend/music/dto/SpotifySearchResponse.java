package com.magic.backend.music.dto;

import lombok.*;
import java.util.List;

/**
 * Aggregated search response from Spotify — holds tracks, artists, albums.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SpotifySearchResponse {
    private List<SpotifyTrackDto> tracks;
    private List<SpotifyArtistDto> artists;
    private List<SpotifyAlbumDto> albums;
}
