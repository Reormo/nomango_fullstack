-- Read-only verification to run after the one-time schema migration.
SHOW CREATE TABLE folder;
SHOW CREATE TABLE saved_place;
SELECT COUNT(*) AS illegal_system_types FROM folder
WHERE system_type IS NOT NULL AND system_type <> 'FAVORITES';
SELECT user_id, system_type, COUNT(*) AS folder_count
FROM folder WHERE system_type = 'FAVORITES'
GROUP BY user_id, system_type HAVING COUNT(*) > 1;
SELECT folder_id, place_id, COUNT(*) AS membership_count
FROM saved_place GROUP BY folder_id, place_id HAVING COUNT(*) > 1;
