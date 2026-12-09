-- =====================================================================
-- TaskFlow — sample data for MySQL
--
-- Run AFTER schema.sql:
--   mysql -u root -p < database/schema.sql
--   mysql -u root -p < database/seed.sql
--
-- Note: the application also seeds demo rows on first start (app.seed-data).
-- If you use this file, you can set app.seed-data=false to avoid duplicates,
-- or truncate the table first (see the commented TRUNCATE below).
-- =====================================================================

USE task_management;

-- Optional: start from a clean table
-- TRUNCATE TABLE tasks;

INSERT INTO tasks (title, description, status, due_date, created_at) VALUES
('Submit internship report',
 'Add the final PDF with annexures and get the guide''s signature.',
 'PENDING', DATE_ADD(CURDATE(), INTERVAL 2 DAY), NOW(6)),

('Prepare project demo',
 'Rehearse the task manager walkthrough: create, edit, complete and delete.',
 'PENDING', DATE_ADD(CURDATE(), INTERVAL 4 DAY), NOW(6)),

('Fix login form validation',
 'Empty fields should show a clear inline error message.',
 'PENDING', DATE_SUB(CURDATE(), INTERVAL 1 DAY), NOW(6)),

('Review pull request #12',
 'Check the new dashboard layout and leave review comments.',
 'PENDING', DATE_ADD(CURDATE(), INTERVAL 1 DAY), NOW(6)),

('Update README with setup steps',
 'Document the H2 quick start and the MySQL profile.',
 'COMPLETED', DATE_SUB(CURDATE(), INTERVAL 2 DAY), NOW(6)),

('Team stand-up notes',
 'Share the summary with the team on the group chat.',
 'COMPLETED', DATE_SUB(CURDATE(), INTERVAL 3 DAY), NOW(6));
