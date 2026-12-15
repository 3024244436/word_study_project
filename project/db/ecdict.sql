-- ============================================================================
-- ECDICT offline dictionary table (powers US-04 word auto-fill lookup).
--
-- 1. Run `db/init.sql` first so the `vocab` database exists.
-- 2. Run this script to create the `dict` table.
-- 3. Optional full import: obtain `ecdict.csv` from https://github.com/skywind3000/ECDICT
--    and run the LOAD DATA LOCAL INFILE statement below (with local_infile enabled).
-- ============================================================================

USE vocab;

CREATE TABLE IF NOT EXISTS dict (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  word        VARCHAR(64)  NOT NULL,
  phonetic    VARCHAR(64),
  definition  TEXT,                    -- English definition
  translation TEXT,                    -- Chinese translation
  pos         VARCHAR(24),             -- part-of-speech ratios, e.g. "n:80/v:20"
  collins     INT          DEFAULT 0,
  oxford      INT          DEFAULT 0,
  tag         VARCHAR(64),             -- exam tags
  bnc         INT          DEFAULT 0,
  frq         INT          DEFAULT 0,  -- frequency rank (smaller = more common)
  exchange    TEXT,                    -- word forms (past/plural/ing/...)
  detail      TEXT,
  audio       TEXT,
  PRIMARY KEY (id),
  KEY idx_dict_word (word),
  KEY idx_dict_tag (tag),
  KEY idx_dict_frq (frq)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Optional full CSV import (update path to your local ecdict.csv):
-- LOAD DATA LOCAL INFILE 'E:/word_study_project/project/db/ecdict.csv'
--   INTO TABLE dict
--   CHARACTER SET utf8mb4
--   FIELDS TERMINATED BY ',' OPTIONALLY ENCLOSED BY '"'
--   LINES TERMINATED BY '\n'
--   IGNORE 1 LINES
--   (word, phonetic, definition, translation, pos, collins, oxford, tag, bnc, frq, exchange, detail, audio);
