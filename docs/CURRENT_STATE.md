# CURRENT_STATE.md

> 현재 진행 상태를 다음 세션/다른 AI가 이전 채팅 없이 이어받을 수 있도록 기록한다.
> Secret은 기록하지 않는다.

## Current Task
- 사용자 흐름 개선 로드맵의 1단계 `destination/place data cleanup` 진행 중
- 1D-A: legacy 장소 유형 코드/API/frontend 의존 제거 및 검증 완료
- 1D-B: 로컬 MySQL legacy `place_type` 물리 컬럼 제거 완료
- 다음 작업: destination/city와 개별 place 데이터 모델 분리 및 country/city 메타데이터 정리
## Current Branch
- `feat/user-flow-foundation`
- 기능 작업과 검증은 이 브랜치에서 진행한다.

## Base Commit
- `33ff266`
- Commit: `refactor: legacy placeType 제거`
- 1D-A 완료 커밋이며, 1D-B DB 정리 작업의 기준 커밋이다.
## Completed
- 작업 트리 정리(로드맵 0단계) 완료
- 장소 카테고리 enum 도입 및 영속화 완료
- 600개 seed/DB 장소를 7개 카테고리로 재분류 완료: `LANDMARK/CULTURE/NATURE/FOOD/SHOPPING/EXPERIENCE/STAY`
- 대표 보정: 긴자 식스 → `SHOPPING`, 오다이바 해변공원 → `NATURE`
- Backend Entity/DTO/Service/seed/test에서 legacy 장소 유형 필드 의존 제거
- 일회성 카테고리 backfill runner 제거
- Timeline/TripPlace 응답을 `placeCategory` + `placeCategoryLabel`로 전환
- Frontend 전체를 `placeCategory` + `placeCategoryLabel` 계약으로 전환
- legacy frontend category 유틸 및 테스트 제거/교체
- Source grep 기준 legacy 참조 0건 확인

- 1D-B 완료
  - 로컬 MySQL `place.place_type` 물리 컬럼 제거
  - 제거 전 600개 장소의 `place_category` NULL 0건 / invalid 0건 확인
  - `place_type` 인덱스 및 제약 없음 확인
  - 제거 후 장소 600개 유지 / `place_category` NULL 0건 확인
  - repo-wide 실행 코드의 `place_type` / `placeType` 참조 0건 확인
  - `frontend/scripts/prepare-place-images.cjs`를 `placeCategory` 계약으로 전환
## Important Decisions
- 도쿄/오사카/홍콩/서울/제주는 개별 장소가 아니라 destination/city 개념으로 취급한다.
- Home은 랜덤 개별 장소가 아니라 destination을 추천한다.
- Home/Search/Recommend는 Destination Explore 화면으로 수렴한다.
- 장소 카테고리는 `LANDMARK/CULTURE/NATURE/FOOD/SHOPPING/EXPERIENCE/STAY`만 사용한다.
- 장소 상세의 핵심 액션은 `저장`과 `기존 일정에 추가`다.
- 지도 열기는 국내 KakaoMap, 해외 Google Maps를 사용하고 좌표를 우선한다.
- AI 역할은 일정 생성이 아니라 사용자가 선택한 장소의 `AI 동선 최적화`다.
- Hibernate `ddl-auto=update`에 컬럼 삭제를 맡기지 않는다.
- DB의 legacy `place_type` 물리 컬럼 제거는 별도 1D-B 작업으로 진행한다.

## Verification
- Backend: `.\gradlew.bat test` 성공
- Frontend: `npm test -- --watchAll=false` 성공 — 75 test suites, 551 tests passed
- Frontend: `npm run build` 성공 (`Compiled successfully`)
- Repository: `git diff --check` 성공
- `backend/src/main`, `backend/src/test`, `frontend/src` legacy source grep 0건

## Known Issues / Drift
- 로컬 MySQL 스키마에는 아직 legacy `place_type` 물리 컬럼이 남아 있다.
- `GET /api/recommendations`는 아직 JPA `Place[]`를 직접 반환하며 `placeCategoryLabel`이 없다.
- destination/city와 개별 place의 데이터 모델 분리는 아직 완료되지 않았다.
- 국내/해외, country, city 메타데이터 정리는 아직 남아 있다.
- Header/Footer 고정, Home/Search/Recommend UX 개편 등 후속 로드맵 작업이 남아 있다.
- Frontend의 오래된 의존성/Browserslist 경고는 별도 유지보수 작업으로 다룬다.

## Remaining Work
1. destination/city와 개별 place 데이터 모델 분리
2. domestic/international, country, city 메타데이터 정리
3. 검색 개편
4. Destination Explore 화면 구현
5. Home → Recommend → 일정 흐름 순차 개선
## Blockers
- 없음
