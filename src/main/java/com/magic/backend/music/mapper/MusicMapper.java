package com.magic.backend.music.mapper;

import com.magic.backend.music.dto.*;
import com.magic.backend.music.entity.FavoriteSong;
import com.magic.backend.music.entity.Playlist;
import com.magic.backend.music.entity.PlaylistTrack;
import com.magic.backend.music.entity.Song;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface MusicMapper {

    // ─── Song ───────────────────────────────────────────────────────────

    @Mapping(target = "id", source = "id")
    SongResponse toSongResponse(Song song);

    Song toSongEntity(SpotifyTrackDto dto);

    // ─── Playlist ────────────────────────────────────────────────────────

    @Mapping(target = "relationshipId", source = "relationship.id")
    @Mapping(target = "createdById", source = "createdBy.id")
    @Mapping(target = "createdByName", source = "createdBy.email")
    @Mapping(target = "favorite", source = "favorite")
    @Mapping(target = "trackCount", ignore = true)
    @Mapping(target = "tracks", ignore = true)
    PlaylistResponse toPlaylistResponse(Playlist playlist);

    // ─── PlaylistTrack ───────────────────────────────────────────────────

    @Mapping(target = "addedById", source = "addedBy.id")
    @Mapping(target = "addedByName", source = "addedBy.email")
    @Mapping(target = "addedAt", source = "createdAt")
    @Mapping(target = "song", source = "song")
    PlaylistTrackResponse toPlaylistTrackResponse(PlaylistTrack track);

    List<PlaylistTrackResponse> toPlaylistTrackResponseList(List<PlaylistTrack> tracks);

    // ─── FavoriteSong ─────────────────────────────────────────────────────

    @Mapping(target = "relationshipId", source = "relationship.id")
    @Mapping(target = "addedById", source = "addedBy.id")
    @Mapping(target = "addedByName", source = "addedBy.email")
    @Mapping(target = "addedAt", source = "createdAt")
    @Mapping(target = "song", source = "song")
    FavoriteSongResponse toFavoriteSongResponse(FavoriteSong favoriteSong);

    List<FavoriteSongResponse> toFavoriteSongResponseList(List<FavoriteSong> favorites);
}
