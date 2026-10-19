-- REVIEW PHOTO STORAGE SCHEMA: review before running; back up MySQL first.
-- This file is NOT automatically executed by the V8 PATCH.
CREATE TABLE review_photo (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    review_id BIGINT NOT NULL,
    object_key VARCHAR(180) NOT NULL,
    content_type VARCHAR(32) NOT NULL,
    display_order INT NOT NULL,
    UNIQUE KEY uk_review_photo_object_key (object_key),
    KEY idx_review_photo_review_id (review_id),
    CONSTRAINT fk_review_photo_review FOREIGN KEY (review_id) REFERENCES review(id)
);
