package com.magic.backend.music.dto;

import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlaylistTrackResponse {
    private UUID id;
    private int displayOrder;
    private UUID addedById;
    private String addedByName;
    private OffsetDateTime addedAt;
    private SongResponse song;
}
