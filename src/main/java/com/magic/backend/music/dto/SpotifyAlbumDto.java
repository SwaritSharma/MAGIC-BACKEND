package com.magic.backend.music.dto;

import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SpotifyAlbumDto {
    private String spotifyId;
    private String name;
    private String artistName;
    private String coverArtUrl;
    private Integer releaseYear;
    private Integer totalTracks;
    private List<SpotifyTrackDto> tracks;
}
