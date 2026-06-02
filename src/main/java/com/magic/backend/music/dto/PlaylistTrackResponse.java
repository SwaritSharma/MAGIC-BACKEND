package com.magic.backend.music.dto;

import lombok.*;
import java.time.LocalDateTime;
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
    private LocalDateTime addedAt;
    private SongResponse song;
}
