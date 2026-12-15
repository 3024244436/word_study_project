-- Run this once in MySQL to create the database and core tables.
-- Persistence is MyBatis-Plus (no auto-DDL), so this script initializes the schema.
-- utf8mb4 is used so 4-byte characters (emoji, CJK) can be stored safely.
-- Note: Root/affix tables (US-08) have been intentionally omitted per project scope.

CREATE DATABASE IF NOT EXISTS vocab
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_general_ci;

USE vocab;

-- 1. Accounts. Table is `app_user` because `user` is a reserved word in MySQL.
CREATE TABLE IF NOT EXISTS app_user (
  id                 BIGINT       NOT NULL AUTO_INCREMENT,
  name               VARCHAR(64)  NOT NULL,
  password           VARCHAR(100),            -- BCrypt hash
  daily_new_limit    INT          NOT NULL DEFAULT 20,   -- max new words per day (US-10)
  daily_review_limit INT          NOT NULL DEFAULT 200,  -- max review words per day (US-10)
  created_at         DATETIME,
  PRIMARY KEY (id),
  UNIQUE KEY uk_app_user_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. Per-day review log (enforces daily new/review limits for US-10).
CREATE TABLE IF NOT EXISTS review_log (
  id        BIGINT NOT NULL AUTO_INCREMENT,
  user_id   BIGINT NOT NULL,
  log_date  DATE   NOT NULL,
  reviewed  INT    NOT NULL DEFAULT 0,
  correct   INT    NOT NULL DEFAULT 0,
  new_count INT    NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_review_log (user_id, log_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. Decks / wordbooks (US-02).
CREATE TABLE IF NOT EXISTS wordbook (
  id           BIGINT      NOT NULL AUTO_INCREMENT,
  user_id      BIGINT,
  name         VARCHAR(64) NOT NULL,
  color        VARCHAR(16),
  daily_target INT         NOT NULL DEFAULT 0,   -- study plan: new words/day (0 = none)
  created_at   DATETIME,
  PRIMARY KEY (id),
  KEY idx_wordbook_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. Vocabulary entries + spaced-repetition state (US-04, US-05, US-06, US-07).
-- `term` is the headword (avoids `word`/`text` reserved-word issues).
CREATE TABLE IF NOT EXISTS word (
  id               BIGINT        NOT NULL AUTO_INCREMENT,
  user_id          BIGINT,
  wordbook_id      BIGINT        NOT NULL,
  term             VARCHAR(128)  NOT NULL,
  phonetic         VARCHAR(128),
  meaning          VARCHAR(512),
  example          VARCHAR(512),
  tags             VARCHAR(255),
  reps             INT           NOT NULL DEFAULT 0,    -- consecutive successful reviews
  interval_days    INT           NOT NULL DEFAULT 0,    -- days until next review
  ease             DECIMAL(4,2)  NOT NULL DEFAULT 2.50, -- SM-2 ease factor (>= 1.30)
  wrong            TINYINT(1)    NOT NULL DEFAULT 0,    -- 1 = currently in mistakes book
  wrong_count      INT           NOT NULL DEFAULT 0,    -- total incorrect answers
  mastered         TINYINT(1)    NOT NULL DEFAULT 0,    -- 1 = graduated, never quizzed again
  due_date         DATE,                                -- next review date
  last_reviewed_at DATETIME,
  created_at       DATETIME,
  PRIMARY KEY (id),
  KEY idx_word_user_due (user_id, due_date),
  KEY idx_word_book (wordbook_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
