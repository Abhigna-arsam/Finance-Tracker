-- ============================================================
--  FinTrack — MySQL Database Schema
--  Run this ONLY for initial manual setup.
--  Spring Boot with ddl-auto=update will also auto-create tables.
-- ============================================================

CREATE DATABASE IF NOT EXISTS finance_tracker
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE finance_tracker;

-- ── Users ───────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS users (
  id          BIGINT          NOT NULL AUTO_INCREMENT,
  full_name   VARCHAR(100)    NOT NULL,
  email       VARCHAR(150)    NOT NULL,
  password    VARCHAR(255)    NOT NULL,
  created_at  DATETIME(6)     DEFAULT CURRENT_TIMESTAMP(6),

  PRIMARY KEY (id),
  UNIQUE KEY uk_users_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ── Incomes ─────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS incomes (
  id          BIGINT          NOT NULL AUTO_INCREMENT,
  user_id     BIGINT          NOT NULL,
  amount      DECIMAL(15,2)   NOT NULL,
  source      VARCHAR(100)    NOT NULL,
  date        DATE            NOT NULL,
  description VARCHAR(500)    DEFAULT NULL,
  created_at  DATETIME(6)     DEFAULT CURRENT_TIMESTAMP(6),

  PRIMARY KEY (id),
  CONSTRAINT fk_incomes_user FOREIGN KEY (user_id)
    REFERENCES users (id) ON DELETE CASCADE,
  INDEX idx_incomes_user_date (user_id, date DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ── Expenses ────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS expenses (
  id          BIGINT          NOT NULL AUTO_INCREMENT,
  user_id     BIGINT          NOT NULL,
  amount      DECIMAL(15,2)   NOT NULL,
  category    VARCHAR(100)    NOT NULL,
  date        DATE            NOT NULL,
  description VARCHAR(500)    DEFAULT NULL,
  created_at  DATETIME(6)     DEFAULT CURRENT_TIMESTAMP(6),

  PRIMARY KEY (id),
  CONSTRAINT fk_expenses_user FOREIGN KEY (user_id)
    REFERENCES users (id) ON DELETE CASCADE,
  INDEX idx_expenses_user_date     (user_id, date DESC),
  INDEX idx_expenses_user_category (user_id, category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ── Sample seed data (optional) ─────────────────────────────
-- Password below is BCrypt hash of "password123"
INSERT IGNORE INTO users (full_name, email, password) VALUES
  ('Demo User', 'demo@fintrack.com',
   '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi');
