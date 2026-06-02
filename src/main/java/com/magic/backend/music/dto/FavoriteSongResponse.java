package com.magic.backend.music.dto;

import lombok.*;
import java.time.LocalDateTime;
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
    private LocalDateTime addedAt;
    private SongResponse song;
}
