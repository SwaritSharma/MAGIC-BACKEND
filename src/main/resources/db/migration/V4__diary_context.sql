-- Flyway Migration V4: Personal Diary Context Schema

CREATE TABLE diary_entries (
    id VARCHAR(36) PRIMARY KEY,
    author_id VARCHAR(36) NOT NULL,
    content TEXT NOT NULL,
    mood VARCHAR(50) NOT NULL,
    tags VARCHAR(255),                  -- Comma-separated tag representations
    is_favorite BOOLEAN DEFAULT FALSE,
    entry_date DATE NOT NULL,
    
    -- Tuffy AI-ready Semantic Enhancements
    mood_intensity INT DEFAULT 5,       -- Scaled rating from 1 to 10
    ai_processed BOOLEAN DEFAULT FALSE,  -- True once Tuffy parses facts from this entry
    emotional_summary TEXT,             -- Cached LLM context summary for fast vector lookup
    
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (author_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Optimize for fast calendar ranges and personal date searches
CREATE INDEX idx_diary_author_date ON diary_entries(author_id, entry_date);
