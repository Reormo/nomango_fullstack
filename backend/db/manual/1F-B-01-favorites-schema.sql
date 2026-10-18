-- NomanGo 1F-B MANUAL, ONE-TIME, MySQL 8.x migration.
-- STOP: DO NOT execute until DB backup + 1F-B-preflight-readonly.sql checks pass.
-- NEVER re-run 1E-A / previous migrations. Do not execute this file twice.
-- MySQL DDL commits implicitly; in a failure, examine schema, do not blindly retry.

ALTER TABLE folder
    ADD COLUMN system_type VARCHAR(20) NULL;

-- NULL values remain allowed, so ordinary user folders are unaffected.
-- Only one non-NULL FAVORITES row per user can exist.
ALTER TABLE folder
    ADD CONSTRAINT uk_folder_user_system_type UNIQUE (user_id, system_type);

-- Prevent concurrent writes from storing the same place twice in one folder.
-- Must first confirm there are no existing duplicate (folder_id, place_id) rows.
ALTER TABLE saved_place
    ADD CONSTRAINT uk_saved_place_folder_place UNIQUE (folder_id, place_id);

-- No existing folder is renamed, reclassified, deleted, or inserted here.
-- System favorite folders will be created lazily by the backend.
