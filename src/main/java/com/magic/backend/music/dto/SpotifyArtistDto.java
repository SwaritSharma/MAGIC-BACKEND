package com.magic.backend.music.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SpotifyArtistDto {
    private String spotifyId;
    private String name;
    private String imageUrl;
    private Integer popularity;
    private String[] genres;
}
