# CURRENT_STATE.md

> 현재 진행 상태를 다음 세션/다른 AI가 이전 채팅 없이 이어받을 수 있도록 기록한다.
> Secret은 기록하지 않는다.

## Current Task
- 1F 검색/여행지 UX V1-V5 구현 및 프론트 검증 완료 (2026-10-19)
- 검색/도시/장소 상세 이동 시 검색어, 페이지, 카테고리, 더 보기 수, 스크롤 복원 확인
- 다음 작업: 장소 상세 페이지 5대 기능(길찾기, 리뷰, 일정 추가, 일반 폴더 저장, 좋아요) 현황 점검과 UX 개선
- 개발 로드맵은 v0.2 임시본이며 이후 누락 기능 및 단계 번호를 사용자와 함께 확정

## Current Branch
- `feat/destination-place-model`
- 기능 작업과 검증은 이 브랜치에서 진행한다.

## Source Revision
- 검색 V1-V5 작업 기준 HEAD: `31c31b75325ea35ee96140d5fc779c7e1c6ee4c8` (커밋 전)
- 2026-10-19 마지막 검증 시점에는 22개 미커밋 파일(수정 16 + 미추적 6)이 있었음
- 이 문서의 커밋 후에는 `git log` 및 `git status`에서 새로운 HEAD와 작업 트리 상태를 확인할 것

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

- 1E-A 완료 (로컬 DB + 백엔드)
  - Destination/Scope/Repository, Place.destination 관계 추가
  - 수동 forward migration으로 15개 destination 생성 및 Place 600개 연결
  - 연결 누락 0건, region 불일치 0건, FK 확인
  - `Place.region` 및 기존 조회 API 계약 유지

- 1E-B 구현 (API 및 서비스)
  - Destination 목록/단건/소속 장소 조회 공개 엔드포인트 추가
  - 신규 Place 생성 시 `region`에 해당하는 Destination 필수 연결
  - 기존 추천/검색 API와 `Place.region` 호환 유지
  - 프론트 Destination API 클라이언트 및 회귀 테스트 추가
- 1F 검색/여행지 UX 완료 (로컬 구현 및 브라우저 검증)
  - 국가·여행지·장소 검색 및 최근 검색어 유지, 검색 기본 화면 개선
  - 검색과 여행지 내부 목록에서 `PlaceExploreCard` 공통 사용
  - 카드 폴더 저장/일정 추가를 아이콘+파란 텍스트로 통일
  - 검색 결과 페이지 이동과 상세 복귀 상태(검색어/페이지/스크롤) 유지
  - 여행지 카테고리·내부 검색·더 보기 수 및 상세 복귀 스크롤 유지
  - 여행지 쿼리만 변경될 때 오류 경계의 불필요한 재마운트 방지
  - 추천·상세·검색의 좋아요/일반 폴더 저장 역할 정리, 회귀 테스트 보완

## Important Decisions
- 도쿄/오사카/홍콩/서울/제주는 개별 장소가 아니라 destination/city 개념으로 취급한다.
- Home은 랜덤 개별 장소가 아니라 destination을 추천한다.
- Home/Search/Recommend는 Destination Explore 화면으로 수렴한다.
- 장소 카테고리는 `LANDMARK/CULTURE/NATURE/FOOD/SHOPPING/EXPERIENCE/STAY`만 사용한다.
- 장소 상세의 핵심 액션은 `저장`과 `기존 일정에 추가`다.
- 지도 열기는 국내 KakaoMap, 해외 Google Maps를 사용하고 좌표를 우선한다.
- AI 역할은 일정 생성이 아니라 사용자가 선택한 장소의 `AI 동선 최적화`다.
- Hibernate `ddl-auto=update`에 컬럼 삭제를 맡기지 않는다.
- DB의 legacy `place_type` 물리 컬럼 제거는 1D-B에서 완료했다.
- 1E-A에서는 기존 Place.region을 유지하며 Destination FK만 추가한다.

## Verification
- Backend (기존 마일스톤): `.\gradlew.bat test` 성공 (1D); 1E-A `.\gradlew.bat build` 성공 (이번 1F 변경 후 재검증한 결과는 아님)
- Frontend (2026-10-19, V5): 84/84 test suites, 592/592 tests passed
- Frontend (2026-10-19, V5): `npm run build` 성공 (`Compiled successfully`)
- Browser: 사용자가 검색→상세→복귀, 검색→도시→복귀, 도시 더 보기/상세→복귀 스크롤을 정상 확인
- Repository: `git -c core.whitespace=cr-at-eol diff --check` 성공; 점검 시 스테이징 0개
- 실제 API/DB 연결을 통한 즐겨찾기/폴더 저장 동작과 프로덕션 배포는 별도 검증 필요

## Known Issues / Drift
- `destination_id` DB 컬럼은 아직 nullable이다. 기존 600건과 신규 Place 생성 시 FK 연결은 되지만, DB 자체 NOT NULL 강제는 후속 검증 후 진행한다.
- `GET /api/recommendations`는 아직 JPA `Place[]`를 직접 반환하며 `placeCategoryLabel`이 없다.
- Home의 여행지 중심 추천, Recommend 추천 UX, 일정 생성/편집 UX는 후속 개편 대상이다.
- 상세 페이지의 리뷰 작성·일정 추가·국내/해외 길찾기·사진 표시 방식 등 요구사항은 추가 구현/검증이 필요하다.
- Header/Footer 고정, 공통 모달, 반응형 및 배포 통합 검증은 남아 있다.
- Frontend의 오래된 의존성/Browserslist 경고는 별도 유지보수 작업으로 다룬다.

## Remaining Work
1. 1F 변경사항의 Git 커밋·feature branch push (사용자 승인 및 로컬 검증 조건)
2. 장소 상세 페이지: 길찾기(국내 Kakao/해외 Google), 리뷰 1~5점, 기존 일정 추가, 일반 폴더 저장, 좋아요
3. 장소 상세 사진 비율/블러 배경과 모바일 액션·정보 구조 UX 개선
4. Home 여행지 중심 추천, Recommend, 일정 편집, AI 동선 최적화 및 MyPage UX 점검
5. 풀스택 API/DB·모바일 실기기·배포 통합 검증

## Blockers
- 없음
