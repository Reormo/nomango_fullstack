-- NomanGo destination/place 모델 분리를 위한 수동 forward migration
-- 기존 place.region은 Search/Recommend 호환을 위해 아직 유지한다.
SET NAMES utf8mb4;

CREATE TABLE destination (
    id bigint NOT NULL AUTO_INCREMENT,
    code varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
    name varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
    country_code varchar(2) COLLATE utf8mb4_unicode_ci NOT NULL,
    country_name varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
    scope enum('DOMESTIC','OVERSEAS') COLLATE utf8mb4_unicode_ci NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_destination_code (code)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;

INSERT INTO destination
(code, name, country_code, country_name, scope)
VALUES
    ('seoul', '서울', 'KR', '대한민국', 'DOMESTIC'),
    ('busan', '부산', 'KR', '대한민국', 'DOMESTIC'),
    ('jeju', '제주', 'KR', '대한민국', 'DOMESTIC'),
    ('gyeongju', '경주', 'KR', '대한민국', 'DOMESTIC'),
    ('tokyo', '도쿄', 'JP', '일본', 'OVERSEAS'),
    ('osaka', '오사카', 'JP', '일본', 'OVERSEAS'),
    ('hong-kong', '홍콩', 'HK', '홍콩', 'OVERSEAS'),
    ('bangkok', '방콕', 'TH', '태국', 'OVERSEAS'),
    ('chiang-mai', '치앙마이', 'TH', '태국', 'OVERSEAS'),
    ('da-nang', '다낭', 'VN', '베트남', 'OVERSEAS'),
    ('phu-quoc', '푸꾸옥', 'VN', '베트남', 'OVERSEAS'),
    ('manila', '마닐라', 'PH', '필리핀', 'OVERSEAS'),
    ('cebu', '세부', 'PH', '필리핀', 'OVERSEAS'),
    ('new-york', '뉴욕', 'US', '미국', 'OVERSEAS'),
    ('los-angeles', '로스앤젤레스', 'US', '미국', 'OVERSEAS');

ALTER TABLE place
    ADD COLUMN destination_id bigint DEFAULT NULL,
    ADD KEY idx_place_destination_id (destination_id);

UPDATE place p
JOIN destination d
  ON d.code = CASE p.region
      WHEN '서울' THEN 'seoul'
      WHEN '부산' THEN 'busan'
      WHEN '제주' THEN 'jeju'
      WHEN '경주' THEN 'gyeongju'
      WHEN '도쿄' THEN 'tokyo'
      WHEN '오사카' THEN 'osaka'
      WHEN '홍콩' THEN 'hong-kong'
      WHEN '방콕' THEN 'bangkok'
      WHEN '치앙마이' THEN 'chiang-mai'
      WHEN '다낭' THEN 'da-nang'
      WHEN '푸꾸옥' THEN 'phu-quoc'
      WHEN '마닐라' THEN 'manila'
      WHEN '세부' THEN 'cebu'
      WHEN '뉴욕' THEN 'new-york'
      WHEN '로스앤젤레스' THEN 'los-angeles'
      ELSE NULL
  END
SET p.destination_id = d.id
WHERE p.destination_id IS NULL;

ALTER TABLE place
    ADD CONSTRAINT fk_place_destination
    FOREIGN KEY (destination_id)
    REFERENCES destination (id);