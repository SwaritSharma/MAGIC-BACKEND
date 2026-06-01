-- V6_1__music_ai_hardening.sql
-- Adds fields for Tuffy AI readiness and analytics to Music Context

-- 1. Songs: Add popularity and genres
ALTER TABLE songs
ADD COLUMN popularity INT,
ADD COLUMN genres VARCHAR(500);

-- 2. Playlists: Add AI metadata
ALTER TABLE playlists
ADD COLUMN ai_generated BOOLEAN DEFAULT FALSE,
ADD COLUMN playlist_category VARCHAR(50);

-- 3. Favorite Songs: Add emotional reasoning
ALTER TABLE favorite_songs
ADD COLUMN emotional_reason VARCHAR(500);

-- 4. Indexes for Performance (Phase 6 Performance Audit preemptive fix)
-- Add indexes for commonly queried fields to prevent slow queries as tables grow
CREATE INDEX IF NOT EXISTS idx_playlist_tracks_playlist_id ON playlist_tracks(playlist_id);
CREATE INDEX IF NOT EXISTS idx_favorite_songs_relationship_id ON favorite_songs(relationship_id);
CREATE INDEX IF NOT EXISTS idx_songs_spotify_id ON songs(spotify_id);
