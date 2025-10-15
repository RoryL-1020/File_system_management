-- VSAS Database Schema
-- To be implemented by Developer during Sprint 1

-- Users table
CREATE TABLE IF NOT EXISTS users (
    user_id VARCHAR(50) PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    email VARCHAR(100) NOT NULL,
    phone_number VARCHAR(20),
    full_name VARCHAR(100) NOT NULL,
    user_type VARCHAR(20) NOT NULL DEFAULT 'REGULAR',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_email (email)
);

-- Scrolls table (for Sprint 2)
CREATE TABLE IF NOT EXISTS scrolls (
    scroll_id VARCHAR(50) PRIMARY KEY,
    scroll_name VARCHAR(255) NOT NULL,
    uploader_id VARCHAR(50) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_size BIGINT,
    upload_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_modified TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    download_count INT DEFAULT 0,
    upload_count INT DEFAULT 1,
    FOREIGN KEY (uploader_id) REFERENCES users(user_id),
    INDEX idx_uploader (uploader_id),
    INDEX idx_upload_date (upload_date)
);

-- Admin user seed data
INSERT INTO users (user_id, username, password_hash, email, full_name, user_type) 
VALUES ('ADMIN001', 'admin', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewYpfQC6W4FRHgC.', 'admin@vsas.com', 'System Administrator', 'ADMIN')
ON DUPLICATE KEY UPDATE user_id=user_id;
-- Default admin password: Admin123!
