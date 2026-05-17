-- ============================================================
--  SMART MUSEUM EXPLORER - DATABASE SETUP (UPDATED)
--  Includes: feedback table, updated artifacts schema
--  Run this SQL in MySQL before starting the backend.
-- ============================================================

CREATE DATABASE IF NOT EXISTS museum_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE museum_db;

-- ============================================================
--  TABLE: categories
-- ============================================================
CREATE TABLE IF NOT EXISTS categories (
    id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

-- ============================================================
--  TABLE: dynasties
-- ============================================================
CREATE TABLE IF NOT EXISTS dynasties (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100) NOT NULL UNIQUE,
    start_year INT,
    end_year   INT
);

-- ============================================================
--  TABLE: regions
-- ============================================================
CREATE TABLE IF NOT EXISTS regions (
    id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

-- ============================================================
--  TABLE: artifacts
-- ============================================================
CREATE TABLE IF NOT EXISTS artifacts (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    artifact_code  VARCHAR(20) UNIQUE,
    name           VARCHAR(200) NOT NULL,
    category_id    BIGINT,
    dynasty_id     BIGINT,
    region_id      BIGINT,
    material       VARCHAR(100),
    period         VARCHAR(100),
    century        VARCHAR(50),
    museum_name    VARCHAR(200),
    deity_or_motif VARCHAR(100),
    description    TEXT,
    image_path     VARCHAR(300),
    image_url      VARCHAR(500),
    source_url     VARCHAR(500),
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL,
    FOREIGN KEY (dynasty_id)  REFERENCES dynasties(id)  ON DELETE SET NULL,
    FOREIGN KEY (region_id)   REFERENCES regions(id)    ON DELETE SET NULL
);

-- ============================================================
--  TABLE: feedback  (NEW)
--  Stores visitor feedback and star ratings
-- ============================================================
CREATE TABLE IF NOT EXISTS feedback (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    visitor_name VARCHAR(100) NOT NULL,
    comment      TEXT,
    rating       INT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    created_at   DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================
--  Sample seed data for feedback
-- ============================================================
INSERT IGNORE INTO feedback (visitor_name, comment, rating, created_at) VALUES
('Priya Sharma',   'Absolutely breathtaking collection. The Nataraja sculpture left me speechless!', 5, NOW() - INTERVAL 5 DAY),
('Rahul Verma',    'Very well presented digital experience. Loved the vintage feel.', 4, NOW() - INTERVAL 3 DAY),
('Ananya Singh',   'Informative and beautiful. Would love more regional artifacts.', 4, NOW() - INTERVAL 2 DAY),
('Vikram Patel',   'The coin collection is extraordinary. Highly recommend.', 5, NOW() - INTERVAL 1 DAY),
('Meera Krishnan', 'Good experience overall. Some descriptions could be more detailed.', 3, NOW());
