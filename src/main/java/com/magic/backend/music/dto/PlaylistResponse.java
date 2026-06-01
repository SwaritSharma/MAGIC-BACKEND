package com.magic.backend.music.dto;

import lombok.*;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlaylistResponse {
    private UUID id;
    private UUID relationshipId;
    private UUID createdById;
    private String createdByName;
    private String name;
    private String description;
    private String coverEmoji;
    private boolean favorite;
    private boolean aiGenerated;
    private String playlistCategory;
    private int trackCount;
    private List<PlaylistTrackResponse> tracks;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
