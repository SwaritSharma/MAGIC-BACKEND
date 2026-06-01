ALTER TABLE user_preferences
    ADD COLUMN preferred_response_length VARCHAR(50) DEFAULT 'MEDIUM',
    ADD COLUMN communication_style VARCHAR(50) DEFAULT 'FRIENDLY',
    ADD COLUMN proactive_suggestions_enabled BOOLEAN DEFAULT TRUE,
    ADD COLUMN memory_reminders_enabled BOOLEAN DEFAULT TRUE,
    ADD COLUMN diary_reminders_enabled BOOLEAN DEFAULT TRUE,
    ADD COLUMN tuffy_notifications_enabled BOOLEAN DEFAULT TRUE;

CREATE TABLE tuffy_facts (
    id BINARY(16) NOT NULL,
    relationship_id BINARY(16) NOT NULL,
    user_id BINARY(16),
    fact TEXT NOT NULL,
    fact_type VARCHAR(50) NOT NULL,
    confidence DOUBLE NOT NULL DEFAULT 1.0,
    source_type VARCHAR(50) NOT NULL,
    source_reference_id BINARY(16),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    FOREIGN KEY (relationship_id) REFERENCES relationships(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

CREATE INDEX idx_tuffy_facts_relationship_id ON tuffy_facts(relationship_id);
CREATE INDEX idx_tuffy_facts_user_id ON tuffy_facts(user_id);
CREATE INDEX idx_tuffy_facts_fact_type ON tuffy_facts(fact_type);

CREATE TABLE tuffy_conversation_sessions (
    id BINARY(16) NOT NULL,
    relationship_id BINARY(16) NOT NULL,
    user_id BINARY(16) NOT NULL,
    title VARCHAR(255),
    started_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_message_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    FOREIGN KEY (relationship_id) REFERENCES relationships(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX idx_tuffy_sessions_relationship_id ON tuffy_conversation_sessions(relationship_id);
CREATE INDEX idx_tuffy_sessions_user_id ON tuffy_conversation_sessions(user_id);

CREATE TABLE tuffy_messages (
    id BINARY(16) NOT NULL,
    session_id BINARY(16) NOT NULL,
    sender_type VARCHAR(20) NOT NULL, -- USER or TUFFY
    content TEXT NOT NULL,
    context_used JSON,
    audio_url VARCHAR(1000),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    FOREIGN KEY (session_id) REFERENCES tuffy_conversation_sessions(id) ON DELETE CASCADE
);

CREATE INDEX idx_tuffy_messages_session_id ON tuffy_messages(session_id);

CREATE TABLE tuffy_recommendations (
    id BINARY(16) NOT NULL,
    relationship_id BINARY(16) NOT NULL,
    user_id BINARY(16) NOT NULL,
    recommendation_type VARCHAR(50) NOT NULL,
    content TEXT NOT NULL,
    action_url VARCHAR(1000),
    is_dismissed BOOLEAN NOT NULL DEFAULT FALSE,
    is_completed BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    FOREIGN KEY (relationship_id) REFERENCES relationships(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX idx_tuffy_recs_relationship_id ON tuffy_recommendations(relationship_id);
CREATE INDEX idx_tuffy_recs_user_id ON tuffy_recommendations(user_id);

CREATE TABLE tuffy_insights (
    id BINARY(16) NOT NULL,
    relationship_id BINARY(16) NOT NULL,
    insight_type VARCHAR(50) NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    confidence DOUBLE NOT NULL DEFAULT 1.0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    FOREIGN KEY (relationship_id) REFERENCES relationships(id) ON DELETE CASCADE
);

CREATE INDEX idx_tuffy_insights_relationship_id ON tuffy_insights(relationship_id);
