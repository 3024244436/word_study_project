package com.vocab.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Self-healing schema check that runs once at startup.
 * Ensures the review_log table and incremental columns exist without dropping or rewriting data.
 */
@Component
@Order(1)
public class DbSchemaRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DbSchemaRunner.class);

    private final JdbcTemplate jdbc;

    public DbSchemaRunner(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) {
        exec("CREATE TABLE IF NOT EXISTS review_log ("
                + "id BIGINT NOT NULL AUTO_INCREMENT,"
                + "user_id BIGINT NOT NULL,"
                + "log_date DATE NOT NULL,"
                + "reviewed INT NOT NULL DEFAULT 0,"
                + "correct INT NOT NULL DEFAULT 0,"
                + "new_count INT NOT NULL DEFAULT 0,"
                + "PRIMARY KEY (id),"
                + "UNIQUE KEY uk_review_log (user_id, log_date)"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

        ensureColumn("app_user", "daily_new_limit", "INT NOT NULL DEFAULT 20");
        ensureColumn("app_user", "daily_review_limit", "INT NOT NULL DEFAULT 200");
        ensureColumn("wordbook", "daily_target", "INT NOT NULL DEFAULT 0");
        ensureColumn("word", "wrong", "TINYINT(1) NOT NULL DEFAULT 0");
        ensureColumn("word", "wrong_count", "INT NOT NULL DEFAULT 0");
        ensureColumn("word", "mastered", "TINYINT(1) NOT NULL DEFAULT 0");
    }

    private void ensureColumn(String table, String column, String definition) {
        try {
            Integer count = jdbc.queryForObject(
                    "SELECT COUNT(*) FROM information_schema.COLUMNS "
                            + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = ?",
                    Integer.class, table, column);
            if (count == null || count == 0) {
                exec("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
                log.info("DB schema: added missing column {}.{}", table, column);
            }
        } catch (Exception e) {
            log.warn("DB schema: could not ensure {}.{} — {}", table, column, e.getMessage());
        }
    }

    private void exec(String sql) {
        try {
            jdbc.execute(sql);
        } catch (Exception e) {
            log.warn("DB schema: statement failed — {}", e.getMessage());
        }
    }
}
