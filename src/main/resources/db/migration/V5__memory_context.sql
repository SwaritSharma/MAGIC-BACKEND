-- Flyway Migration V5: Memory Vault Context Schema

CREATE TABLE memories (
    id VARCHAR(36) PRIMARY KEY,
    relationship_id VARCHAR(36) NOT NULL,
    created_by_id VARCHAR(36) NOT NULL,
    title VARCHAR(255) NOT NULL,
    caption VARCHAR(255),
    description TEXT,
    memory_date DATE NOT NULL,
    is_favorite BOOLEAN DEFAULT FALSE,
    location VARCHAR(255),
    type VARCHAR(50) DEFAULT 'MEMORY',
    
    -- Tuffy AI-ready Bounded Context Pre-allocations
    emotional_summary TEXT,
    memory_importance_score INT DEFAULT 5,  -- Importance rating from 1 to 10
    ai_processed BOOLEAN DEFAULT FALSE,     -- Toggle flag for LLM analysis indexing
    
    -- Anniversary notification pre-allocations
    anniversary_reminder_date DATE,
    
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (relationship_id) REFERENCES relationships(id) ON DELETE CASCADE,
    FOREIGN KEY (created_by_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE memory_comments (
    id VARCHAR(36) PRIMARY KEY,
    memory_id VARCHAR(36) NOT NULL,
    author_id VARCHAR(36) NOT NULL,
    content TEXT NOT NULL,
    edited BOOLEAN DEFAULT FALSE,
    edited_at TIMESTAMP NULL,
    
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (memory_id) REFERENCES memories(id) ON DELETE CASCADE,
    FOREIGN KEY (author_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE memory_attachments (
    id VARCHAR(36) PRIMARY KEY,
    memory_id VARCHAR(36) NOT NULL,
    s3_key VARCHAR(512) NOT NULL,
    content_type VARCHAR(100) NOT NULL,
    file_size BIGINT NOT NULL,
    display_order INT DEFAULT 0,
    type VARCHAR(50) DEFAULT 'IMAGE',
    
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (memory_id) REFERENCES memories(id) ON DELETE CASCADE
);

-- Join table for Memory's simplified @ElementCollection Set<String> tags
CREATE TABLE memory_tags (
    memory_id VARCHAR(36) NOT NULL,
    tag VARCHAR(100) NOT NULL,
    PRIMARY KEY (memory_id, tag),
    FOREIGN KEY (memory_id) REFERENCES memories(id) ON DELETE CASCADE
);

-- Compound indexes for high-speed date paging and target searches
CREATE INDEX idx_memories_rel_date ON memories(relationship_id, memory_date DESC);
CREATE INDEX idx_memories_rel_fav ON memories(relationship_id, is_favorite);
CREATE INDEX idx_comments_mem ON memory_comments(memory_id);
CREATE INDEX idx_attachments_mem ON memory_attachments(memory_id);
CREATE INDEX idx_tags_mem ON memory_tags(memory_id);
