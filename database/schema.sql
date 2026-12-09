-- =====================================================================
-- TaskFlow — MySQL database schema
-- Database: task_management
--
-- Usage (MySQL command line):
--   mysql -u root -p < database/schema.sql
--
-- Or open this file in MySQL Workbench and run it.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS task_management
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE task_management;

-- ---------------------------------------------------------------------
-- tasks
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS tasks (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    title       VARCHAR(100) NOT NULL,
    description VARCHAR(255) DEFAULT NULL,
    status      VARCHAR(30)  NOT NULL DEFAULT 'PENDING',
    due_date    DATE         DEFAULT NULL,
    created_at  DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

-- Helpful index for the dashboard filters / overdue query
CREATE INDEX idx_tasks_status_due_date ON tasks (status, due_date);
