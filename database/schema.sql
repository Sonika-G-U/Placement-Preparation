-- ============================================================================
-- PlacementPrep - MySQL 8 Database Schema
-- Demonstrates all 6 relational tables, primary keys, foreign keys, and indexes
-- Note: Hibernate (ddl-auto=update) also creates/updates these automatically.
-- ============================================================================

CREATE DATABASE IF NOT EXISTS placementprep_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE placementprep_db;

-- 1. Users Table (Students & Administrators)
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'STUDENT',
    college VARCHAR(150),
    branch VARCHAR(100),
    graduation_year INT,
    bio TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 2. Companies Table
CREATE TABLE IF NOT EXISTS companies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    industry VARCHAR(100),
    website VARCHAR(200),
    headquarters VARCHAR(120),
    description TEXT,
    logo_color VARCHAR(20) DEFAULT '#1e3a8a',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 3. Interview Experiences Table
CREATE TABLE IF NOT EXISTS interview_experiences (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    company_id BIGINT NOT NULL,
    job_role VARCHAR(100) NOT NULL,
    interview_date DATE NOT NULL,
    num_rounds INT NOT NULL,
    difficulty VARCHAR(20) NOT NULL,
    technical_questions TEXT,
    coding_questions TEXT,
    hr_questions TEXT,
    experience_description TEXT NOT NULL,
    preparation_tips TEXT,
    final_result VARCHAR(20) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_exp_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_exp_company FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE,
    INDEX idx_exp_company (company_id),
    INDEX idx_exp_difficulty (difficulty),
    INDEX idx_exp_role (job_role)
);

-- 4. Interview Questions Table (Question Bank)
CREATE TABLE IF NOT EXISTS interview_questions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category VARCHAR(20) NOT NULL,
    question_text TEXT NOT NULL,
    answer_hint TEXT,
    difficulty VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    company_tag VARCHAR(80),
    created_by BIGINT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_q_user FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_q_category (category)
);

-- 5. Bookmarks Table (Student Saved Experiences)
CREATE TABLE IF NOT EXISTS bookmarks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    experience_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_user_experience UNIQUE (user_id, experience_id),
    CONSTRAINT fk_bm_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_bm_exp FOREIGN KEY (experience_id) REFERENCES interview_experiences(id) ON DELETE CASCADE
);

-- 6. Feedback Table (Experience Reviews & Ratings)
CREATE TABLE IF NOT EXISTS feedback (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    experience_id BIGINT NULL,
    rating INT NOT NULL,
    comment TEXT NOT NULL,
    category VARCHAR(50) DEFAULT 'EXPERIENCE_REVIEW',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_fb_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_fb_exp FOREIGN KEY (experience_id) REFERENCES interview_experiences(id) ON DELETE CASCADE
);
