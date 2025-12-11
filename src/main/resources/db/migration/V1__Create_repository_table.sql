-- Create repository table
-- This table stores GitHub repository information with caching support

CREATE TABLE IF NOT EXISTS repository (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,          -- Primary key
    owner VARCHAR(255) NOT NULL,                   -- Repository owner
    repo_name VARCHAR(255) NOT NULL,               -- Repository name
    full_name VARCHAR(255) NOT NULL,               -- Full name (owner/repo_name)
    description TEXT,                              -- Repository description
    clone_url VARCHAR(512) NOT NULL,               -- Clone URL
    stars INT NOT NULL DEFAULT 0,                  -- Star count
    created_at DATETIME NOT NULL,                  -- Repository creation time
    cached_at DATETIME NOT NULL DEFAULT NOW(),     -- Cache time
    UNIQUE KEY uk_owner_repo (owner, repo_name)    -- Unique index: avoid duplicate caching
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Index optimization
CREATE INDEX idx_repo_owner ON repository(owner);
CREATE INDEX idx_repo_cached_at ON repository(cached_at);
