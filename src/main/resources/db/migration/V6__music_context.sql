-- Flyway Migration V6: Music Context Schema
-- MAGIC Music Context: Spotify metadata cache + shared playlists + couple favorites
-- No audio streaming. No MP3 hosting. Spotify is metadata-only.

-- ─────────────────────────────────────────────────────────────
-- 1. songs — Local Spotify metadata cache
-- ─────────────────────────────────────────────────────────────
CREATE TABLE songs (
    id VARCHAR(36) PRIMARY KEY,
    spotify_id VARCHAR(100) NOT NULL,
    title VARCHAR(255) NOT NULL,
    artist_name VARCHAR(255) NOT NULL,
    artist_spotify_id VARCHAR(100),
    album_name VARCHAR(255),
    album_spotify_id VARCHAR(100),
    cover_art_url VARCHAR(512),
    preview_url VARCHAR(512),          -- Spotify 30s preview URL (nullable — not always available)
    duration_ms INT,
    release_year INT,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT uq_songs_spotify_id UNIQUE (spotify_id)
);

-- ─────────────────────────────────────────────────────────────
-- 2. playlists — Relationship-scoped shared playlists
-- ─────────────────────────────────────────────────────────────
CREATE TABLE playlists (
    id VARCHAR(36) PRIMARY KEY,
    relationship_id VARCHAR(36) NOT NULL,
    created_by_id VARCHAR(36) NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    cover_emoji VARCHAR(10),           -- e.g. 🎶❤️🌙
    is_favorite BOOLEAN DEFAULT FALSE,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (relationship_id) REFERENCES relationships(id) ON DELETE CASCADE,
    FOREIGN KEY (created_by_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ─────────────────────────────────────────────────────────────
-- 3. playlist_tracks — Ordered playlist ↔ song join table
-- ─────────────────────────────────────────────────────────────
CREATE TABLE playlist_tracks (
    id VARCHAR(36) PRIMARY KEY,
    playlist_id VARCHAR(36) NOT NULL,
    song_id VARCHAR(36) NOT NULL,
    added_by_id VARCHAR(36) NOT NULL,
    display_order INT DEFAULT 0,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (playlist_id) REFERENCES playlists(id) ON DELETE CASCADE,
    FOREIGN KEY (song_id) REFERENCES songs(id) ON DELETE CASCADE,
    FOREIGN KEY (added_by_id) REFERENCES users(id) ON DELETE CASCADE,

    CONSTRAINT uq_playlist_track UNIQUE (playlist_id, song_id)
);

-- ─────────────────────────────────────────────────────────────
-- 4. favorite_songs — Couple's shared song favorites
-- ─────────────────────────────────────────────────────────────
CREATE TABLE favorite_songs (
    id VARCHAR(36) PRIMARY KEY,
    relationship_id VARCHAR(36) NOT NULL,
    song_id VARCHAR(36) NOT NULL,
    added_by_id VARCHAR(36) NOT NULL,
    note VARCHAR(500),                 -- Optional: "our first dance song 💃"

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (relationship_id) REFERENCES relationships(id) ON DELETE CASCADE,
    FOREIGN KEY (song_id) REFERENCES songs(id) ON DELETE CASCADE,
    FOREIGN KEY (added_by_id) REFERENCES users(id) ON DELETE CASCADE,

    CONSTRAINT uq_favorite_song UNIQUE (relationship_id, song_id)
);

-- ─────────────────────────────────────────────────────────────
-- 5. Link songs to existing domains (optional FKs)
-- ─────────────────────────────────────────────────────────────
ALTER TABLE memories
    ADD COLUMN song_id VARCHAR(36) NULL,
    ADD CONSTRAINT fk_memories_song FOREIGN KEY (song_id) REFERENCES songs(id) ON DELETE SET NULL;

ALTER TABLE diary_entries
    ADD COLUMN song_id VARCHAR(36) NULL,
    ADD CONSTRAINT fk_diary_entries_song FOREIGN KEY (song_id) REFERENCES songs(id) ON DELETE SET NULL;

-- ─────────────────────────────────────────────────────────────
-- 6. Performance Indexes
-- ─────────────────────────────────────────────────────────────
CREATE INDEX idx_songs_spotify_id ON songs(spotify_id);
CREATE INDEX idx_songs_artist ON songs(artist_spotify_id);
CREATE INDEX idx_playlists_relationship ON playlists(relationship_id);
CREATE INDEX idx_playlists_favorite ON playlists(relationship_id, is_favorite);
CREATE INDEX idx_playlist_tracks_playlist ON playlist_tracks(playlist_id, display_order);
CREATE INDEX idx_playlist_tracks_song ON playlist_tracks(song_id);
CREATE INDEX idx_favorite_songs_relationship ON favorite_songs(relationship_id);
CREATE INDEX idx_memories_song ON memories(song_id);
CREATE INDEX idx_diary_entries_song ON diary_entries(song_id);
