package com.magic.backend.music.dto;

import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FavoriteSongResponse {
    private UUID id;
    private UUID relationshipId;
    private UUID addedById;
    private String addedByName;
    private String note;
    private String emotionalReason;
    private OffsetDateTime addedAt;
    private SongResponse song;
}
