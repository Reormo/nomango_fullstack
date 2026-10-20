-- MANUAL, FORWARD-ONLY SQL. NEVER run during npm start/bootRun or on production blindly.
-- Requires a verified DB backup and inspecting INFORMATION_SCHEMA first.
-- These columns are NULL for historical rows so unknown prior activity is not
-- falsely counted as having occurred in the last 30 days.
--
-- Preflight (read-only):
-- SELECT table_name,column_name FROM information_schema.columns
-- WHERE table_schema = database()
--   AND table_name IN ('saved_place','review') AND column_name = 'created_at';
-- Expected: zero rows before applying. If columns exist, STOP and compare.
--
-- IMPORTANT: Use a controlled operator-applied migration only in an approved
-- local/test database. MySQL DDL auto-commits; START TRANSACTION is NOT a rollback.
ALTER TABLE saved_place ADD COLUMN created_at DATETIME(6) NULL;
ALTER TABLE review ADD COLUMN created_at DATETIME(6) NULL;

-- Optional performance indexes. Check INFORMATION_SCHEMA.STATISTICS first.
CREATE INDEX idx_saved_place_created_at_place ON saved_place (created_at, place_id);
CREATE INDEX idx_review_created_at_place ON review (created_at, place_id);

-- Read-only post-check; never backfill historical rows to the current timestamp:
-- SELECT COUNT(*) FROM saved_place WHERE created_at IS NULL;
-- SELECT COUNT(*) FROM review WHERE created_at IS NULL;
-- SELECT COUNT(*) FROM saved_place WHERE created_at >= UTC_TIMESTAMP() - INTERVAL 30 DAY;
-- SELECT COUNT(*) FROM review WHERE created_at >= UTC_TIMESTAMP() - INTERVAL 30 DAY;
