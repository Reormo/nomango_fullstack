-- Read-only MySQL 8.x safety checks; run against the intended DB before 1F-B migration.
SELECT DATABASE() AS active_database, VERSION() AS mysql_version;
SHOW CREATE TABLE folder;
SHOW CREATE TABLE saved_place;
SHOW CREATE TABLE users;

-- Must return zero rows. Do not auto-delete or consolidate duplicates.
SELECT folder_id, place_id, COUNT(*) AS duplicate_rows
FROM saved_place
GROUP BY folder_id, place_id
HAVING COUNT(*) > 1;

-- These remain normal folders, NOT automatic favorites.
SELECT user_id, name, COUNT(*) AS same_named_folders
FROM folder
WHERE name = '좋아하는 장소'
GROUP BY user_id, name;

-- Should have no 'system_type' yet; otherwise inspect partial application.
SELECT TABLE_NAME, COLUMN_NAME, DATA_TYPE
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME IN ('folder', 'saved_place')
  AND COLUMN_NAME IN ('system_type', 'user_id', 'folder_id', 'place_id')
ORDER BY TABLE_NAME, COLUMN_NAME;

-- Check pre-existing constraints to avoid duplicate index definitions.
SELECT TABLE_NAME, INDEX_NAME, NON_UNIQUE,
       GROUP_CONCAT(COLUMN_NAME ORDER BY SEQ_IN_INDEX) AS index_columns
FROM information_schema.STATISTICS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME IN ('folder', 'saved_place')
GROUP BY TABLE_NAME, INDEX_NAME, NON_UNIQUE
ORDER BY TABLE_NAME, INDEX_NAME;
