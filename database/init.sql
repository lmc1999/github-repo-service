-- 数据库创建（如果不存在）
CREATE DATABASE IF NOT EXISTS github_repo_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE github_repo_db;

-- 仓库信息表（符合三范式：无冗余、主键唯一、依赖完全）
CREATE TABLE IF NOT EXISTS repository (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,          -- 主键
    owner VARCHAR(255) NOT NULL,                   -- 仓库所有者
    repo_name VARCHAR(255) NOT NULL,               -- 仓库名称
    full_name VARCHAR(255) NOT NULL,               -- 完整名称（owner/repo_name）
    description TEXT,                              -- 仓库描述
    clone_url VARCHAR(512) NOT NULL,               -- 克隆URL
    stars INT NOT NULL DEFAULT 0,                  -- 星数
    created_at DATETIME NOT NULL,                  -- 创建时间
    cached_at DATETIME NOT NULL DEFAULT NOW(),     -- 缓存时间
    UNIQUE KEY uk_owner_repo (owner, repo_name)    -- 唯一索引：避免重复缓存
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 索引优化
CREATE INDEX idx_repo_owner ON repository(owner);
CREATE INDEX idx_repo_cached_at ON repository(cached_at);
