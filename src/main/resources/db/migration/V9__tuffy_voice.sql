ALTER TABLE user_preferences
    ADD COLUMN voice_provider VARCHAR(50) DEFAULT 'ELEVEN_LABS',
    ADD COLUMN voice_name VARCHAR(100) DEFAULT 'alloy',
    ADD COLUMN speech_speed DOUBLE DEFAULT 1.0,
    ADD COLUMN speech_pitch DOUBLE DEFAULT 1.0,
    ADD COLUMN speech_enabled BOOLEAN DEFAULT TRUE;

CREATE TABLE voice_sessions (
    id BINARY(16) NOT NULL,
    user_id BINARY(16) NOT NULL,
    relationship_id BINARY(16) NOT NULL,
    started_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ended_at TIMESTAMP NULL,
    duration_seconds INT NOT NULL DEFAULT 0,
    message_count INT NOT NULL DEFAULT 0,
    session_status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (relationship_id) REFERENCES relationships(id) ON DELETE CASCADE
);

CREATE INDEX idx_voice_sessions_user_id ON voice_sessions(user_id);
CREATE INDEX idx_voice_sessions_relationship_id ON voice_sessions(relationship_id);
CREATE INDEX idx_voice_sessions_status ON voice_sessions(session_status);

CREATE TABLE voice_messages (
    id BINARY(16) NOT NULL,
    session_id BINARY(16) NOT NULL,
    speaker VARCHAR(50) NOT NULL,
    transcript TEXT,
    audio_url VARCHAR(1000),
    duration_seconds INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    FOREIGN KEY (session_id) REFERENCES voice_sessions(id) ON DELETE CASCADE
);

CREATE INDEX idx_voice_messages_session_id ON voice_messages(session_id);

CREATE TABLE voice_interactions (
    id BINARY(16) NOT NULL,
    session_id BINARY(16) NOT NULL,
    user_message_id BINARY(16) NOT NULL,
    tuffy_message_id BINARY(16) NOT NULL,
    detected_mood VARCHAR(50),
    response_mood VARCHAR(50),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    FOREIGN KEY (session_id) REFERENCES voice_sessions(id) ON DELETE CASCADE,
    FOREIGN KEY (user_message_id) REFERENCES voice_messages(id) ON DELETE CASCADE,
    FOREIGN KEY (tuffy_message_id) REFERENCES voice_messages(id) ON DELETE CASCADE
);

CREATE INDEX idx_voice_interactions_session_id ON voice_interactions(session_id);

CREATE TABLE voice_preferences (
    id BINARY(16) NOT NULL,
    user_id BINARY(16) NOT NULL UNIQUE,
    voice_provider VARCHAR(50) NOT NULL DEFAULT 'ELEVEN_LABS',
    voice_name VARCHAR(100) NOT NULL DEFAULT 'alloy',
    speech_speed DOUBLE NOT NULL DEFAULT 1.0,
    speech_pitch DOUBLE NOT NULL DEFAULT 1.0,
    speech_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
