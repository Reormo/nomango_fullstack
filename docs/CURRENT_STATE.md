# CURRENT_STATE.md

## 2026-12-31 — 최종 풀스택 통합 후보 (최신 작업 상태)

- 통합 검증 브랜치: `chore/final-fullstack-sync-20261231`; 기존 지정 작업 브랜치 `feat/destination-place-model`의 HEAD `fb42b779a37adcbe84b08fd28a6ca0e5e30d2c48`에서 분기. 기존 브랜치와 main은 유지한다.
- 백엔드 기준: `Reormo/noman-go@3d2ee10abeda74e05a36fe64c1a68df0818b186e` (main). 184개 파일 중 183개 동일, 차이 1개는 사용자가 수정한 600개 장소 description seed SQL. 장소명·지역·테마·주소·좌표·카테고리 600건 동일. Fullstack 백엔드 184개 파일 전부 원본 그대로 보존.
- 프론트엔드 기준: `seungjae223/Graduation_project_front@494acdfd8221af258de9868eb17a2552262d045a` (dev). UI·라우팅·로딩 스켈레톤·스크롤 복원·지도 모달·버튼 애니메이션·일정 삭제 결과 재조회·캐싱·로그인 완료 시 홈 이동·관련 테스트와 react-useanimations 3.1.1 lockfile을 통합한다. 팀원 브랜치의 최신 홈 디자인을 가져오므로 사용자 브라우저 재확인 필요.
- 전체 장소 매핑은 팀원 dev의 599개 대신 기존 Fullstack 600개(미케 비치 패러세일링과 기존 출처·5개 정확한 실서버 ID 메타데이터 포함) 그대로 유지. 팀원의 더 엄격한 resolver(좌표 누락과 잘못된 좌표를 구분, 좌표 없는 카드에는 ID+지역 확인)를 적용하고 Fullstack의 기존 회귀 테스트를 보존하여 600건/잘못된 좌표 회귀 사례를 추가.
- 7개 신규 여행지 대표 사진 원본 SHA 및 출처 JSON 포함. 사진 복구용 배포 워크플로 2개와 전용 복구 스크립트 2개, 팀원 저장소의 output 테스트 산출물/캐시는 가져오지 않는다. 기존 Fullstack 검토 갤러리 스크립트, 600번째 사진과 크레딧은 보존.
- 정적 검증 PASS: 소스 트리 SHA 비교; 백엔드 변경 0개, 기존 추적 파일 삭제 0개, 매핑 600개 및 identityKey 600개, 로컬 이미지 참조 382개 전부 존재, 7개 신규 사진 blob SHA 동일. 별도 JavaScript 실행으로 실제 통합 resolver가 seed 600행을 600개 서로 다른 매핑에 연결하고, 지정 5개 ID 카드 및 잘못된/일부 좌표·지역 미제공 거부 사례를 확인했다. 이 실행 환경에는 브라우저 URL 생성자가 없어 외부 URL의 런타임 검증은 별도 필요.
- NOT_RUN: 통합 전체 Jest, npm production build, Gradle test/build, 브라우저, 실제 API/DB, 외부 이미지 HTTP 및 운영 배포 검증. 기존 백엔드 main의 Backend CI 성공 기록은 이번 통합 테스트가 아니다.
- 운영 DB/EC2/Netlify 및 원본 저장소는 수정하지 않는다. main 병합은 테스트·브라우저 검수와 별도 승인 후 진행한다. 이전 기록은 아래에 보존하며, 위 통합 후보 상태를 가장 최신으로 해석한다.


> 현재 진행 상태를 다음 세션/다른 AI가 이전 채팅 없이 이어받을 수 있도록 기록한다.
> Secret은 기록하지 않는다.
> **현재 협업 방식(2026-10-20):** NomanGo에서는 ChatGPT가 사용자 지정 `feat/destination-place-model` 브랜치에 직접 커밋하고, 사용자가 pull 후 로컬 테스트·브라우저를 검증해 피드백한다. 자세한 규칙은 `docs/PROJECT_RULES.md`를 따른다. 아래 초기 V6~V9 관련 문구는 과거 기록이며 최신 V14 섹션과 사용자 실행 로그를 우선한다.

## 2026-11-09 — 장소 사진 매핑 1차 보완 (로컬 검증 대기)

- 600개 SQL 장소 중 기존 사진 매핑 333개, 미매핑 267개 확인(소스 정적 분석, 운영 DB 전수 결과 아님).
- 1차 15곳 중 출처·피사체·재사용 조건이 특정된 4곳(코엑스 별마당도서관, 혼톰 케이블카, 월트 디즈니 콘서트홀, 코니아일랜드 루나파크)에 640px Wikimedia Commons 원격 썸네일과 출처/라이선스 표기를 추가했다. 기존 333개 매핑과 소유권 판정 규칙 유지.
- 나머지 11곳은 꽃/공원/일반 경관 등 피사체 불일치 가능성, 정확한 시설 위치 또는 저작권 확인 필요로 자동 연결하지 않음. 특히 시라오 가든 후보의 카메라 좌표는 기존 SQL 기준점과 약 2.23km 차이. SQL/DB를 임의 수정하지 않음.
- GitHub 기능 브랜치 첫 사진 커밋(894f153) 후 사용자 로컬 Jest 10/10 PASS 및 프론트 빌드 성공(ESLint 경고 있음). 그러나 2026-11-09 로컬 별마당도서관 상세(id=187)에서 '사진 정보 없음' 표시 재현. 이미지 매핑 부재/외부 Wikimedia 요청 실패 중 정확한 원인은 미확정. 브라우저 Network HTTP 응답 미확인.
- 후속 커밋(4f873f8): 검증된 Wikimedia 썸네일 요청이 실패하면 Commons 파일 리디렉션 URL을 단 한 번 시도하도록 추가. 그래도 실패하면 기존 중립 사진 없음 UI 유지. placeholder data-photo-reason으로 'load-failed'와 'not-mapped' 구분. 새 테스트는 코드만 반영, 로컬 Jest·브라우저 재검증 대기. 프론트엔드 배포 저장소 및 Netlify·EC2 운영 미변경.
- 이번 4개는 최적화된 외부 640px URL을 직접 사용한다. 배포 성능과 운영 안정성을 검증하기 전까지 로컬 파일 다운로드·WebP 변환·배포 전파를 완료한 것으로 간주하지 않는다.

## 2026-11-09 — 장소 사진 보완 추가 진행(최종 검토 전)

- 600개 SQL 장소에 대한 최신 유효 매핑은 333 → 511개. 2026-11-09 신규 보완 사진 178개, SQL 미매핑 89개. 운영 API/브라우저 전체 검증 수치 아님.
- 추가 매핑은 장소명·지역·주소·좌표를 기존 소스에 유지하고, 저작자·Wikimedia Commons 파일·재사용 라이선스 링크를 기록했다. 과거 운영 DB ID를 추정하지 않으며 모든 신규 매핑은 placeId=null. Commons 사진 640px 원격 URL과 실패 시 Commons 리디렉션 1회 재시도 로직 유지.
- 최근 신규 사진 묶음 커밋: 6067798(21개), e22e41d(4개), 4fdf2b2(7개), 6238293(4개), d238cbf(2개), 57f3aaf(3개), 990303c(5개), 9b8553c(3개), 5c0ebd2(4개), 5bf0a83(6개), 8b9ecdf(4개). 첫 4개는 기존 894f153에 기록.
- 프론트 로컬 전용 검토 HTML 생성기 frontend/scripts/build-photo-additions-review.cjs 커밋 fd92f7a. PHOTO_REVIEW_BATCH 기본값 `2026-11-09-batch-06`로 최신 **서촌마을 교체 1개 + 신규 40개(총 41개)**를 표시하며 기존 333개를 포함하지 않는다. 어색한 사진 / 로드 실패만 JSON으로 내보낼 수 있다.
- 생성기는 GitHub 소스 내용 기반 V8 격리 실행에서 HTML 67건(최종 일괄 정적 재검증 대기), 기존 사진 섞임 0건, 동일 장소 키/URL 중복 0건으로 정적 확인. 로컬 Jest 전체·빌드·브라우저 실제 사진 로딩은 이번 추가분 기준 미실행. 과거 첫 4개 사진은 사용자가 로컬 브라우저 표시 확인. 이후 신규 사진 63개는 아직 사용자가 확인하지 않음.
- 적절한 시설 사진/재사용 권한을 검증할 수 없는 후보는 강제 적용하지 않고 보류. 남은 200개 중 영업장·호텔·불명확한 체험은 별도 확인 필요. 사용자 명시적으로 **모두 보완된 뒤 신규 사진만 모은 HTML 검토 → 문제 사진만 교체 → 만족 승인 → 배포** 순서를 요청했으므로, 미검증 사진을 채우거나 조기 배포하지 않는다.
- 실제 프론트 배포 저장소, Netlify, EC2, 운영 DB는 미변경. 배포는 별도 승인과 롤백 검토 후 진행.

## Current Task
- 1F 검색/여행지 UX V1-V5 구현 및 프론트 검증 완료 (2026-10-19)
- 검색/도시/장소 상세 이동 시 검색어, 페이지, 카테고리, 더 보기 수, 스크롤 복원 확인
- 장소 상세 V7.1: 전용 웜그레이 네비게이션, 별도 리뷰 작성, 깜빡임 수정까지 사용자 브라우저 검증 완료. 프론트 86/86 스위트·604/604 테스트와 빌드 통과 (미커밋).
- 리뷰 V8.4: 프론트 전체 88/88 스위트·619/619 테스트 및 빌드 통과, 빈 상태·리뷰 작성 화면 사용자 브라우저 검증 완료. V8.2 백엔드 테스트와 bootJar 빌드 성공. 실제 사진 저장소·DB 연동은 아직 검증 전.
- 현재 작업 V9-A: 새 리뷰 페이지 공개 GET / 리뷰 작성 인증 경계 회귀 테스트, 실행 중인 백엔드 403 원인 진단, DB 백업·스토리지 연동 준비. 서버 재시작/DB 변경은 자동 실행하지 않음.
- V9-D R2 임시 업로드·비공개 조회·공개 조회·삭제 성공, V9-F 로컬 review_photo 스키마 생성·검증 성공 (사용자 로그). V9-G 별도 8081 서버에서 JPA validate·새 API 확인을 진행하며, 기존 8080 서버는 변경하지 않음.
- 리뷰 동영상 첨부와 전체 장소 소개글 재작성은 로드맵 후반으로 보류
- 개발 로드맵은 v0.2 임시본이며 이후 누락 기능 및 단계 번호를 사용자와 함께 확정

## Current Branch
- `feat/destination-place-model`
- 기능 작업과 검증은 이 브랜치에서 진행한다.

## Source Revision
- 검색 V1-V5 기능 브랜치 반영 커밋: `74d24003d369b78228e7098e63aff9fc450594ec`
- feature branch push 완료 및 clean working tree 로그 확인 (2026-10-19)
- V6~V8.4 코드는 로컬 미커밋 상태. V9 PATCH는 해당 로컬 버전을 기준으로 보호 검사 후 적용한다.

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
- 상세 V6는 길찾기·리뷰 작성·일정 추가·사진 표시를 구현 대상으로 포함했다. 사용자 화면에서 사진 처리 UX를 확인했으나 V6 전체 자동검증 결과는 별도 확인이 필요하다.
- 상세 V7(적용 및 검증 대기): 앱 공통 Footer 5개 메뉴와 상세 3개 메뉴를 동일한 높이에서 240ms 좌우 전환. 일반 Footer 화이트, 상세 Footer 웜그레이. 상세 주소는 기본 정보로 이동하고 해시태그 제거, 리뷰는 별도 `/detail/review?id=` 작성 페이지에 1~5개 별 선택 제공.
- 리뷰 사진·동영상 업로드는 API·스토리지 계약이 없어 이번 V7에 저장 기능을 포함하지 않는다. 가짜 첨부 동작을 만들지 말고 V8 미디어 업로드 설계 후 구현한다.
- 장소 소개글의 전면 수정은 데이터 품질 정비 단계의 후반 작업으로 보류한다.
- Header/Footer 고정, 공통 모달, 반응형 및 배포 통합 검증은 남아 있다.
- Frontend의 오래된 의존성/Browserslist 경고는 별도 유지보수 작업으로 다룬다.

## Remaining Work
1. 상세 V7 PATCH 적용 후 frontend/backend 테스트·빌드 및 브라우저 전환 모션과 뒤로가기 검증
2. 리뷰 실제 DB 저장·권한 점검, 리뷰 사진·동영상 업로드 API/저장소 설계 및 구현
3. Home 여행지 중심 추천, Recommend, 일정 편집, AI 동선 최적화 및 MyPage UX 점검
4. 풀스택 API/DB·모바일 실기기·배포 통합 검증
5. 최후반 작업: 장소 600건 소개글 품질 검토 및 전면 재작성

## Blockers
- 없음

## V10 Search / Main Navigation UX (2026-10-20)
- Current local frontend snapshot supplied by user: `NOMANGO_V10_CURRENT_SOURCE_20261020_014606.zip`.
- PATCH prepared for search query/recent-keyword boundary remount prevention; detail query boundary unchanged.
- Main tab header back controls removed only for `/search`, `/recommend`, `/schedule`, `/mypage`; subpage back actions retained.
- Main tab root-to-root 190ms left/right page entry motion added; no query/subpage motion; reduced-motion setting respected.
- Main footer top corners rounded 18px and separated from content with border/shadow; detail quick-action rail remains intact.
- Status: PATCH prepared from local snapshot. Applying in user's IntelliJ tree, Windows tests/build, and browser verification are not yet confirmed.

## V10.1 Search Loading Continuity / Destination Hero (2026-10-20)
- Existing Search URL changes keep route identity (V10); V10.1 preserves the last completed place-result cards through a new keyword's in-flight request so the entire list does not blink out and reappear. The displayed heading reflects the last completed query until the new response lands.
- Recent-search refresh keeps existing recent chips visible; no redundant loading message is shown while data exists. Empty/error states and request race protection remain.
- Destination Explore removed the in-hero and loading/error "back to search" links. The common Header back control remains.
- Status: code patch prepared against the user's uploaded local source plus the previously supplied V10 edits. Local browser confirmation and full frontend test/build are still pending.

### HOME_V11_DESTINATION_FIRST (2026-10-20)
- Home switched from individual place recommendations to the real Destination catalog with ALL/DOMESTIC/OVERSEAS filters and direct destination links.
- Local patch checks passed. Browser UX verification and full Jest/build remain pending.

### HOME_V11_1_UI_TIDY (2026-10-20)
- Home destination whole-list expands inline instead of navigating to Search; nearby entry and automatic geolocation request removed from Home.
- Search route-heading keyboard focus cue uses underline rather than native black rectangle; route focus itself remains accessible.
- Source replay and whitespace checks passed; actual browser and local Jest/build still pending.

### HOME_V12_PERSONALIZED_RANKINGS (2026-10-20)
- Home: existing search, personal trip resume/start card, theme and create actions, genuine city top 10 and 30-day recently viewed place top 7.
- City badge is small at top-left of thumbnail. Hot-place large photos have 4-second autoplay, pointer drag, and clone-loop; reduced-motion disables autoplay.
- New public read-only GET /api/home/rankings; no database migration. Only recorded authenticated place views count toward the 30-day ranking.
- Source replay and frontend syntax checks passed. Local Windows Jest, backend compilation, runtime rankings, and browser interactions not yet validated.

### HOME_V12_1_TICKET_PREVIEW (2026-10-20)
- Home: PLAN YOUR TRIP, boarding-pass trip cards, and clearly labelled preview city/hot-place photos.
- Existing Home CSS changes preserved; appended namespaced V12.1 rules only.
- Preview cards do not navigate to guessed DB IDs. Local browser and Windows Jest checks pending.

### HOME_V12_3_THUMB_POLISH (2026-10-20)
- Boarding-pass trip action text changed to '계속하기'; route unchanged.
- The home rail range input has a transparent track and a 4px thumb with lower idle and higher hover/focus opacity.
- Hot-place range thumb is clamped at its chosen 0/100 position during and shortly after manual scrubbing, while autoplay loop behavior remains available after the pause.
- Added a regression test for retained manual endpoint selections.
- Browser UX verified and approved by the user on 2026-10-20. V12.3 home UI design is finalized as the baseline; do not change without a new request.
- Frontend Jest/build and independent browser automation remain unverified; user's manual browser acceptance does not imply automated test completion.

### V13_DESTINATION_FIRST_DISCOVERY (2026-10-20)
- Recommend tab first lists real destinations using the public destination API. A selected city opens the existing DestinationExplore view directly.
- DestinationExplore uses existing category chips and in-city search without an extra category heading, plus one cyclic icon+Korean-label sort control: default -> likes -> reviews -> default.
- Like/review counts use the existing public engagement API in <=100-place batches. The entire matching list is sorted before the 12-place render limit.
- URL retains category, search, sorting, visible count; scroll restoration waits for the sorted cards on return from detail.
- Tests cover the cycle, backend aggregation boundaries, failures, and detail navigation.
- GitHub source updated; Jest/build and local-browser validation pending.

### V13_1_RECOMMEND_FILTERS_HOME_POLISH (2026-10-20)
- Home boarding-pass continuation card removes box shadow and removes borders on its perforation cutouts. First three city rank numerals show gold, sky blue and copper lettering without a badge background; hot-place photos no longer display rank overlays.
- The Recommend city chooser first switches between overseas and domestic. Overseas destinations are filtered by real countryCode into All, Japan, Southeast Asia, Americas and Greater China; an Other group is shown for destinations outside those country lists. Domestic currently uses the All group, avoiding invented subregions.
- A destination opened from Recommend includes `from=recommend`, retaining the Recommend bottom-nav active state during category/sort URL changes. Destinations opened through Search keep the Search state.
- Destination place cards show the actual unique-like count underneath their actions after the public engagement data is loaded, including genuine zero. Counts are never fabricated on API failure; the common Search place card remains unchanged unless counts are explicitly supplied.
- Regression tests were added/updated for source-preserving navigation, geographic filtering, like-count display and home overlay removal.
- Changes committed to feature branch; automated Jest/build and user browser validation have not yet been performed.

### V13_2_UNIFIED_LIKE_COUNT_HOME_NOTCH (2026-10-20)
- Home airline ticket perforations use raised, unbordered side cutouts at the dashed seam; flight tickets remain shadowless. All city-rank labels regain a translucent black backing, while first/second/third text retain gold/sky-blue/copper colors.
- Search and DestinationExplore continue to render the exact same PlaceExploreCard implementation. Verified like counts are shown only as numbers immediately under each card's tappable heart, never in the lower actions area.
- Search fetches aggregate counts only for currently visible search-result IDs; DestinationExplore uses its existing full-destination engagement response for ranking and counts.
- Detail page also presents the verified count beneath the top-right favorite heart. Search, destination and detail re-request counts when their own favorite mutation reports confirmed success.
- Failed aggregate requests do not fabricate zero likes; true zero from a complete validated response is shown as 0.
- Tests added or extended for card placement, count fetch/error, and home perforation semantics.
- Source committed on feature branch; local Jest/build, visual notch review and browser verification are pending.

### V13_3_NO_FLICKER_LIKE_REFRESH_TICKET_CUTOUT (2026-10-20)
- The boarding-pass card itself uses intersecting radial alpha masks at the dashed tear seam. Its left/right half-round cutouts are transparent, not merely overpainted with a page background color; legacy fake pseudo-notches are disabled for the boarding-pass variant.
- Keep the last successfully fetched engagement response visible when revalidating after a confirmed favorite change. In destination pages this prevents ranked lists, place names, category labels and heart counts from disappearing mid-refresh. Search and Detail also retain their prior verified numbers during refresh.
- Search suppresses the in-flow successful-favorite text, relying on the heart state/count as feedback. Errors/retry controls remain available in a floating container so search heading and results no longer shift.
- Added regression coverage for retained cards during pending aggregate refresh, Search no-layout-shift feedback, errors still visible, and alpha-mask stylesheet declarations.
- Automated Jest/build and local browser visualization of the mask are still pending. This revision fixes code-level cause, not yet verified on the user's Windows browser.

### V13_4_HEADER_CUTOUT_LOADING (2026-10-20)
- Home header omits the redundant profile/portrait shortcut, and Recommend header omits its search magnifier. The legacy "테마 선택" title is replaced with "추천", consistent with destination-first discovery; centered header spacing remains balanced.
- Preserve genuine transparent round cutouts in the boarding pass. Fine cyan-grey curved stroke arcs are drawn just outside the transparent edge, and a subtle drop shadow is added to each masked ticket.
- PlaceSavingFeedback only displays the folder initial loading hint if there is no verified prior snapshot. Search additionally suppresses the incidental folder-loading hint entirely during favorite actions (without hiding errors/refresh-retry controls). This prevents "저장 상태를 확인하는 중..." from creating a flickering Search toast while likes are revalidated.
- Added component tests for home/recommend header controls, folder refresh vs initial loading, error retention and the ticket arc styles.
- Only remote source/static checks completed. Frontend Jest/build and user browser appearance/interaction checks are pending.

### V13_5_TICKET_SHADOW_FOLDERS_HEADER (2026-10-20)
- The Recommend header now uses the identical centered "너만 오면 go" brand wordmark as Home; no separate Recommend title or magnifier.
- Each continuation ticket now has a stable rail-facing `article.home-boarding-pass-shadow` (the whole-ticket drop-shadow) and a separate inner `.home-boarding-pass-shape` containing the radial transparency masks and thin notch-arc strokes. This prevents a shadow confined/clipped by the ticket's own alpha mask. Rail scroll-snap remains on the outer articles.
- Shared Search and DestinationExplore PlaceExploreCard folder buttons retain the same visual opacity while temporarily disabled during confirmed favorite-state re-reads. The disabled guard is deliberately preserved to avoid competing folder writes during a favorite mutation.
- Added explicit regression tests for the wrapper DOM, outer shadow/inner notch arc, Recommend wordmark, and stable folder-action DOM and CSS across saving-status transitions.
- Remote code changes made without local Jest/build/browser verification. Confirm actual ticket shadow and folder visual behavior in the user's browser before marking design accepted.

### V14_MYPAGE_REBUILD_PHASE_1 (2026-10-20)
- Human-approved scope: rebuild all My Page pages except the existing 1:1 inquiry and inquiry history. Past Travels is an independent page concept, but intentionally excluded from implementation/design until Schedule tab is redesigned.
- Human-approved withdrawal policy: delete the user's reviews AND all associated externally stored review photos permanently, along with personal account data. This is a policy decision, NOT an implemented endpoint. No account deletion route/button was exposed in phase 1. Never claim a successful withdrawal before external-object and relational cleanup are verified; no production data was touched.
- Phase 1: replaced MyPage with a compact account/activity menu; removed all statistics counters, duplicate schedule menu, theme and location settings, and their background requests. Preserves role-guarded Admin access and existing Inquiry route.
- Added an authenticated paginated `GET /api/mypage/reviews?page=&size=` querying solely the authenticated user's reviews, with real place reference, text, rating and review media links. Added the MyReviews page; includes count on its own page rather than MyPage.
- Added validated `PATCH /api/mypage/profile` for nickname editing, including authenticated user ownership, and the new MyProfile page. LOCAL users can use the existing verified email password-reset flow; social users do not see a local-password control.
- Saved Places and Recent Places screens are STILL the prior implementations, not yet redesigned (phase 2). Review edit/delete and permanent account withdrawal are NOT IMPLEMENTED (phase 3+). Do not label V14 fully complete.
- Unit/regression tests have been authored for the modified flows. GitHub-only source review; Gradle, Jest, builds and live DB verification NOT RUN.

### V14-A Past Trips independent page (2026-10-20)
- User confirmed a complete V14 MyPage redesign, preserving only existing inquiry and inquiry-history flows. Account withdrawal policy: delete all owned reviews and review photo attachments permanently, as well as owned personal travel/saved data, subject to a separately implemented, tested deletion flow.
- MyPage links to a new independent `/mypage/past-trips` page. Past-trip eligibility uses trip endDate strictly before local today; this does not assert that the user physically traveled. Lists use the authenticated `GET /api/trips` contract and existing route-result navigation. No new backend endpoint or data migration.
- Subsequent V14-B/C/D work: saved places, recent places, reviews, profile/password and destructive withdrawal; inquiry screens remain unchanged.
- Remote-only source commit; frontend tests/build/browser validation pending.

### V14-B on destination-place-model — saved folders and recent places (2026-10-20)
- Base: feat/destination-place-model @ 50d5bbeab88c7d2daf2abeb4db817482d4c7dce7. Ported only SavedPlaces and RecentPlacesPage layout updates from the separately developed feat/mypage-v14 V14-B; verified both screens' pre-V14-B source blobs were identical between branches before selective port. No cross-branch merge and no changes to V14-A past trips/reviews/profile APIs, inquiry, or Schedule.
- SavedPlaces: compact mobile-first folder cards and saved-place list, folder create/remove/re-read/error retry logic retained; category/real count/photo fallbacks remain source-based. RecentPlacesPage: compact dated list, detail navigation, folder saving and route creation from actual recent-place data; missing timestamps remain explicitly unknown.
- Updated affected component-test selectors to match semantic V14-B markup without weakening behavioral assertions.
- GitHub source commit only. Jest, frontend build, backend Gradle, local database/API and browser verification: NOT_RUN. Review flow with user after git pull --ff-only; failures must be fixed before PASS. Original top-of-file V6-V9 notes are historical; this V14-B entry is newer.

### V14-B follow-up: eager page stylesheet loading (2026-10-20)
- User reported the MyPage V14 markup/data rendering with default blue links and unstyled controls immediately after fast-forward pulling 7d7ab9b; shared screenshot shows app Header/Footer retained their styles while V14 page rules were absent.
- Repository confirms MyPage.css and matching JSX class names are present. Actual browser CSS network/injection state was not observed, so lazy CSS loading/caching is a hypothesis, not a confirmed root cause.
- App.js now eagerly imports the namespaced V14 MyPage, SavedPlaces and RecentPlacesPage CSS before lazy routes; the page components keep their existing imports. A static regression test checks the app entry imports and key selector presence; no page behavior or API contracts changed.
- Remote source update only. Jest/build and user's restarted frontend/browser style verification: NOT_RUN. If styles remain absent, inspect DevTools style rules and failed CSS/chunk requests before further edits.

### V14-B UI polish — consistent MyPage menu icons (2026-10-20)
- User reported that a browser refresh restored the V14 page styling. The speculative eager stylesheet imports from 07f2348 were reverted (route-local CSS imports remain), together with the now-obsolete static preload test. The original transient loading cause is not established.
- MyPage menu icons and avatar now use a matching, decorative inline outline SVG set (luggage, bookmark, history, review, support, account, logout, admin, chevron). No dependencies, routes, data flows, or API contracts changed.
- Added focused rendering/mapping regression test source.
- GitHub source updated; Jest/build/local DB/API and browser verification: NOT_RUN. User browser approval pending.
  
### V14-B next UX pass: hub, recent 20, inquiry action (2026-10-20)
- MyPage: four compact horizontal icon shortcuts without the awkward '나의 여행 기록' heading; account navigation now precedes support; authenticated LOCAL account sees existing email-verified reset route as '비밀번호 변경', social accounts get no LOCAL password action. Main page hides provider/email strings.
- MyProfile: retains nickname edit and LOCAL-only verified reset link, temporarily omits provider/email display pending user policy on editable login identifiers.
- RecentPlaces: reuse the exact shared PlaceExploreCard; show up to 20 server-provided most-recent records without invented view timestamps; backend RecentPlaceService page size now 20 (API response DTO still lacks viewedAt).
- Inquiry: requested write action is now near top of existing inquiry list, modest outlined styling, no pictogram; existing inquiry data/actions untouched.
- Next: saved-folder filters, selection deletion, safe owned-folder delete; review visibility requires live authentication and API response diagnostics. No signup/OAuth schema or policy changes.
- Source-only GitHub implementation; Jest/Gradle/build/runtime/browser NOT_RUN.
  
### V14-B saved-folder filtering, selection removal and folder deletion (2026-10-20)
- SavedPlaces folder screen now uses shared PlaceExploreCard with real place data; in-folder search, seven category chips plus All, cyclic default->likes->reviews sorting using validated /api/places/engagement counts, and explicit multi-checkbox selection removal. Unverified engagement never substitutes fake zero and disables count-based sorting; requery available.
- Folder list now supports removing user-owned normal folders only, with confirmation; backend DELETE /api/folders/{folderId} checks ownership and rejects system FAVORITES. Cascade on Folder.savedPlaces removes memberships but not shared Place objects. No production deletion was executed.
- Mutation status after uncertain write or unverified response blocks repeated writes; read-back and retries remain separate. Bulk removal may partially apply before a failed request; message makes that explicit and does not automatically repeat.
- Updated regression test sources; backend Jest/Gradle/build/browser/API NOT_RUN. User to review V14-B functionality after pull.

### V14-B follow-up: guarded deletion confirmation and recent card tests (2026-10-20)
- Folder deletion and checked-place bulk removal readback returns both confirmed and applied; incomplete removal must not be labeled success. A definite partial failure offers a fresh-list read before reselecting. Unknown outcomes remain locked and never auto-retry writes.
- Removed unused legacy per-card delete handler; deletion is only through explicit selection mode. Recent places deduplicate repeated source records in newest-first order, capped at 20 from the latest 20 returned records.
- Updated old recent list test to target the shared PlaceExploreCard detail control.
- MyReviews source API and service appear connected, but real missing-review symptom requires browser network response/revision and R2 configuration diagnostics; no speculative backend alteration. Jest/Gradle/build/live API/browser NOT_RUN.
  
### V14-B source-level test alignment (2026-10-20)
- Added Mockito regression case for recent-place backend read limit 20 with the authenticated email; updated the previously stale folder-count assertion to expect the retained partial-failure notice. MyPageIcon tests now include LOCAL password lock.
- Runtime Gradle/Jest, browser, authenticated API/DB tests remain NOT_RUN. Full test suite must be run in local Windows environment and failures triaged before marking UI verified.


### V14-B saved places selection UX follow-up (2026-10-20)
- Based on user feedback: LOCAL password-change menu no longer displays its explanatory subtitle; this is presentation only and does not change verification/reset policy.
- FAVORITES system folder is always first (then alphabetic for normal folders) and uses a subtle accent surface. It never exposes an enabled delete checkbox.
- Replaced per-folder delete buttons with one trash icon alongside New Folder; enabling selection reveals circular checkboxes on ordinary folder cards; selected folders are deleted one by one after a single explicit confirmation. Backend ownership/system-folder guard is unchanged. Partial/unknown outcomes never automatically replay DELETE requests; failed/uncertain reads have separate refresh actions.
- Folder detail matches DestinationExplore category search and icon+label sorting control (default/likes/reviews). A red trash icon switches to a simplified, animated selection card that retains only the real place photo, region/category and name beside a circular checkbox. Reduced-motion preference disables transitions.
- Moved New Place action above search/cards. Search already preserves source folderId in the URL and now offers an explicit button back to that folder; it does not silently auto-save to any folder. Returning reloads authenticated folder data.
- Updated source-level React component tests for checkbox mode, FAVORITES protection, folder bulk delete and search-to-folder return. This work only modified the feature branch; no live folder records were deleted.
- Evidence: GitHub branch/commit and code diff checked. Frontend Jest NOT_RUN; frontend build NOT_RUN; backend Gradle NOT_RUN; browser/API/DB integration NOT_RUN. User acceptance pending.


### V14-B follow-up: favorite heart, floating delete and navigation motion (2026-10-20)
- User-approved refinement (source implementation, browser acceptance pending): FAVORITES remains first and undeletable, but no tinted card; its folder icon is an outlined heart while all folder-card colors match.
- On both saved-folder list and folder-place detail, the red trash icon enters multi-select and turns into a neutral '완료' action to leave the mode. Only when one or more enabled checkboxes are selected is a rounded fixed-position '삭제하기' CTA rendered just above the 70px bottom navigation and safe-area inset. Hover/focus applies a red glow; reduced-motion users see no rise animation. The CTA lives outside the animated view so it stays viewport-anchored.
- The header back action on /saved-places is deterministic: folder query => root saved-folder list, root => /mypage, regardless of prior history. Folder list->detail slides in from the right; detail->list slides in from the left; initial deep links do not falsely animate. Existing route transition animations and lazy loading are preserved.
- Main bottom-tab transitions now handle nested /mypage/*, /saved-places, /inquiry*, /my-schedule, /destinations/*, /total, /popular-all and schedule subpages, in addition to the five root tabs. Footer active-tab semantics for inquiry and popular-all match their parent tabs. A route entry retains its chosen motion direction through async rerenders.
- React regression test sources updated for fixed CTA, protected FAVORITES and '완료' toggles, header return destinations, directional folder views and nested-tab transition classification.
- No authentication, folder ownership, deletion API or database schema changes; **no actual folder/place deletion executed**. GitHub source commits and file diffs verified. Jest, npm build, Gradle, browser, device and authenticated API verification: NOT_RUN. Final UX signoff pending user Pull/browser review.


### V14 saved-place animation follow-up — visible transitions and reversible delete (2026-10-20)
- Favorites folder remains topmost, undeletable, and identical in card surface to other folders; outlined heart changed to a solid red filled heart icon (no separate filled background).
- Previous floating '삭제하기' conditionally unmounted at selected-count zero and therefore could never play an exit animation. The control is now permanently present in the SavedPlaces page DOM, with is-visible toggling reversible 300ms transform/opacity/visibility transitions. Hidden state uses aria-hidden/inert and disabled action, so it cannot be focused or clicked. Reduced-motion preference disables movement.
- Main tab entrance motion became stronger (275ms/48px) in the shared App shell, for root-tab changes and nested->tab exits. MyPage->subpage and subpage->MyPage now share the tab slide classes through a new getSubpageTransition helper, including saved root back to /mypage. FolderId changes get a new route transition key and forward/backward directional classes; redundant nested motion is suppressed to avoid double sliding. Header/back routing policies unchanged.
- Regression test sources cover motion-class route pairs and the deletion CTA remaining mounted while its last checkbox is deselected. No production/user deletion executed.
- GitHub branch source/commit inspection only. Jest/build/browser/device tests NOT_RUN; user browser acceptance required. If animations still cannot be perceived, inspect prefers-reduced-motion state, route DOM class/data-page-entry and computed animation-name during navigation before further guesses.


### V14 policy-approved integrated implementation (2026-10-20, validation pending)
- User explicitly accepted policies 1–6: confirm before removing a heart from the FAVORITES folder (keep common cards elsewhere), keep owned bulk folder delete, display up to 20 latest unique visited places, redesign the authored reviews list with owner edit/delete, separate profile nickname and password editing pages (plus link under profile), and retain LOCAL email sign-in plus KAKAO/GOOGLE provider-ID social accounts without requiring social emails. No account auto-link/merge.
- **Saved-folder regressions:** moved `placeIds` declaration before any dependent engagement/sort expression (previous TDZ runtime crash prevented sorting); LIKE and REVIEW sorts use validated real engagement counts. Suppressed favorite *success* feedback in saved-folder view to avoid banner pushing the heading; failure/retry alerts stay. Confirm-unlike applies ONLY within FAVORITES; canceled confirm issues no request, confirmed success reloads owned folder places.
- **Recent places:** added authenticated `POST /api/recent-places` for the existing detail client and validated place/user IDs. Distinct-by-place top-20 query now picks last recorded event by id and sorts by view time; existing duplicate event rows remain rather than claiming a DB migration. Anonymous detail views skip server POST. No recent-item manual delete UI, search, or filters.
- **Authored reviews:** added owner-only `PATCH/DELETE /api/mypage/reviews/{reviewId}`. Rating/comment are editable; existing photos are preserved on edit. Delete removes DB review/photo rows; best-effort R2 object cleanup is registered after DB commit. New cards show existing photo(s), place name, actual region/category, 5-star rating, body, linked detail and inline edit/delete; user confirmation before delete; no duplicate automatic mutation upon uncertain outcome. If public R2 configuration is missing, text reviews remain visible and `photosUnavailable` warning is shown rather than treating everything as an empty list. Live review visibility must still be verified with actual backend API response.
- **MyPage account policy:** `PATCH /api/mypage/password` checks authenticated LOCAL provider, matching current bcrypt hash and shared strong-password policy; social accounts denied. New guarded `/mypage/password` page linked from both MyPage and profile under separate Account Security section; password recovery `/find-password` stays separate. On successful change user is prompted to sign in again and current browser credentials are cleared when they choose that action. **Existing stateless JWTs are not globally revoked** by a password hash change; all-device invalidation would require a separate token version/revocation mechanism and explicit review.
- **Social:** on repeat login preserve the NomanGo nickname already edited by the user; do not overwrite with provider profile nickname. New social members can still lack a verified email via provider-ID-internal DB identity. Existing account collision behavior remains no-auto-merge. LOCAL email still needed as login identifier/password recovery; no email collection added for social users.
- Backend and frontend regression test SOURCE added/updated (recent distinct top20 and POST, owned review modifications, unavailable photo URL, LOCAL password policy, favorites warning, review CRUD and sort ordering). Tests, build, actual authenticated browser/API verification NOT_RUN in remote-only workflow, and no production data mutations executed by assistant.
- Work is kept on the approved feature branch; no main merge/push. Review PHOTO REPLACEMENT remains out of scope: editing a review preserves photos, deletion removes photos. Folder deletion and review R2 cleanup require real DB/storage verification before signoff.


### V14 first local verification and failure reconciliation (2026-10-20)
- User executed backend `./gradlew.bat test`: **136 tests, 1 failed** (`RecentPlaceServiceTest` verified old repository finder). Backend compile/test compilation succeeded; 6 deprecation warnings on existing `@MockBean` usage. Corrected the assertion to `findLatestDistinctPlaces(email, Pageable size 20)`, including a guard that old event query is not invoked.
- User executed frontend `npm test -- --watchAll=false --runInBand`: **100 suites, 4 failed; 700 tests, 5 failed**. Four root causes: stale Recommend route test after city-catalog UX change; 2 stale destination like-count expectations after numeric-only display + separately retained heart; stale folder-count assertion ignoring one membership-hydration read; stale Home ticket shadow CSS selector/string after actual mask/shadow rework. Updated tests to validate current behavior, including the recommended destination URL and actual folder membership-read count.
- User executed frontend `npm run build`: **compiled with warnings, build succeeded**. ESLint dependency notices and browserslist/deprecation notices are not build failures, but remain to triage.
- Frontend test output also reported an empty `img src=""` warning in authored-review cards. Fixed the actual UI by adopting the shared `PlacePhoto` placeholder component and added a regression test that no empty `img src` is emitted.
- **After corrective commits, Gradle/Jest/build have not been re-run** by the user or assistant. The 136/136, 700/700 and warning-free status are NOT claimed. Next step is a local rerun then browser/API verification; do not merge to main.


### V14 post-fix local verification — automated tests green (2026-10-20)
- User confirmed clean working tree, successful `git pull --ff-only origin feat/destination-place-model`, and `HEAD bd7f119` before tests.
- Backend: Windows PowerShell `backend/.\\gradlew.bat test` finished `BUILD SUCCESSFUL in 12s`. This run did not emit a test total; previous run covered 136 tests, but do not claim the exact same count from this abbreviated Gradle output.
- Frontend: `npm test -- --watchAll=false --runInBand` finished **100/100 test suites and 701/701 tests PASS** (37.115s). Previously failed Recommend, DestinationExplore, profileFlows and Home tests now pass. MyReviews and MyPasswordChange tests pass.
- Frontend: `npm run build` produced a deployable optimized build with **warnings**, not an error. Remaining warnings: Node DEP0176 `fs.F_OK` deprecated; outdated Browserslist `caniuse-lite`; ESLint `react-hooks/exhaustive-deps` in App, DestinationExplore, useHomeCarousel, Detail and Search. Test console still contains expected request-failure logs and React `act` warnings. These should be triaged later without claiming warning-free builds.
- Browser flow with real authenticated backend and DB, folder/review deletion, R2 cleanup, social sign-in, password-change JWT invalidation, and mobile UX are **NOT YET VERIFIED**. No user data deletion or deployment was performed during these tests. Feature branch only; `main` unaffected. The status is `automated tests/build PASS, integration/browser pending`, not final signoff.


### V14 post-browser UX request: ratings, folder rename, search sort and home rankings (2026-10-20)
- User confirmed six V14 browser flows were implemented, while requesting another UX pass. Previous tab navigation and floating-delete motions were acceptable and should not be regressed.
- Review editing: replaced select dropdown with five keyboard-accessible star buttons consistent with ReviewWrite; removed duplicate in-page Back arrows from MyReviews/MyProfile/MyPasswordChange/PastTrips and SavedPlaces detail (shared Header owns navigation). Photo URLs that 403/404 now show explicit storage warning; no photos are invented when DB metadata/R2 public base is missing.
- Folder rename: added owner-checked PATCH /api/folders/{folderId}, normal folder only; FAVORITES immutable. In-list pencil and InputDialog with server readback, unchanged bulk deletion.
- Search: cycle DEFAULT -> LIKES -> REVIEWS through a single icon-only button. Stable URL sort state; fetch verified engagement for all results and sort BEFORE pagination. Unverified counts block a claimed popularity rank.
- Home: hide trips with endDate before local today, preserve unknown endDate; enable mouse pointer dragging alongside scrollbar and touch scrolling on rail; lower circular ticket-outline stroke and soften downward/right drop shadow; align responsive footer to app column and grow desktop app max to 720px.
- Home API hot places: replacing recent-view visitor score with the actual recent 30-day FAVORITES unique-user likes + authored review count, both timestamped in UTC and exposed as likeCount/reviewCount/engagementCount. Legacy rows with NULL created_at deliberately excluded; existing city Top10 still ranks real trip counts (2 real city ranks is valid if only two cities have trips).
- DB TIMESTAMP MIGRATION is written but NOT applied: backend/docs/sql/2026-10-20-home-engagement-timestamps.sql. SavedPlace native upsert now writes timestamp. Requires backup/preflight and explicit separately approved DB migration; do NOT let JPA update schema unreviewed.
- Labeled local development-only 10-city and 7-hotspot synthetic fixtures with deterministic counts, enabled with REACT_APP_RANKINGS_DEMO=true only when NODE_ENV=development. Not inserted into actual review/favorite/user/trip tables or mixed with production rankings.
- Tests: added/adjusted backend folder renaming tests, UI rating selector, search sort, past-trip filtering, media-load failure, ranking API contract and demo fixture integrity; other responsive/card test expectations updated. **No post-change Gradle/Jest/build, live DB, R2 or browser verification**. Prior 136 backend / 701 frontend passing tests are the BASELINE, not evidence for this follow-up. Feature branch only; main untouched.
- The ranking requirement is not fully deployed until manual DB schema review/migration and browser/API verification. Review image absence cannot be resolved from frontend alone when no valid photos exist in R2.


### V14 follow-up first local verification and targeted Jest repair (2026-10-20, evening)
- User pulled commit `50286d5` on the correct feature branch with a clean working tree and ff-only update.
- Post-follow-up frontend test run: **100/101 suites PASS, 707/708 tests PASS, 1 FAIL**. The sole failing assertion in `frontend/src/Mypage/profileFlows.test.jsx` used ambiguous `findByRole('button',{name:/도쿄 모음/})`: new separate folder rename button made two matches. This is a **test-selector regression**, not evidence that the actual folder navigation failed.
- Frontend `npm run build`: **SUCCESS WITH WARNINGS** (ESLint React hook dependencies in App/DestinationExplore/useHomeCarousel/Detail/Search, old Browserslist db, Node fs.F_OK deprecation). Console error and React act warnings in otherwise passing Jest tests remain triage items, not additional failed tests.
- Repaired the selector to locate the folder title and its containing folder-open button, with an assertion for the expected class; test title clarified. Source-only GitHub commit `ac30ed2`. The test suite has **NOT been rerun after this fix**; do not label 708/708 green until the user verifies.
- Backend tests were **not included** in these logs, and the new `created_at` database migration is **NOT applied**. Backend `bootRun`/JPA schema updates and real 30-day scoring need separate preflight and verified backup.


### V14 follow-up: user-verified frontend regression suite green (2026-10-20, 18:06 KST)
- The user performed a fast-forward pull `50286d5..e83d570` on `feat/destination-place-model`. Only the targeted test selector and state document changed.
- The focused `src/Mypage/profileFlows.test.jsx` Jest run finished **1/1 suite PASS, 27/27 tests PASS**. Folder entry now tests the exact folder-open button next to the separate rename pencil.
- The user's subsequent full `npm test -- --watchAll=false --runInBand` completed **101/101 suites PASS and 708/708 tests PASS** in 37.089s. No Jest test failures remain at this revision.
- Console contains `Request failed` logs from error-path tests and `act(...)` warnings (SavedPlacesContent, Search, ReviewWrite and suspended effects). These are quality-warning follow-ups, not failed tests.
- The user's previous `npm run build` at `50286d5` succeeded with lint, Browserslist and Node deprecation warnings; it was not rerun for this docs/test-only change. No application runtime code changed in `ac30ed2` or `e83d570`.
- **Latest backend Gradle suite, local DB migration and real 30-day ranking/booking/photo/browser verification are still pending**. No DB migration performed or approved. Preserve the last production-unverified state until authenticated browser and data checks complete.


### V14 follow-up: user-verified backend Gradle test green (2026-10-20, 18:14 KST)
- User checked clean working tree and fast-forward pulled docs-only change `e83d570..90112cb` on feature branch `feat/destination-place-model`.
- User executed `backend/.\\gradlew.bat test` locally: **BUILD SUCCESSFUL in 12s**, five actionable tasks (four executed, one up-to-date). `compileTestJava` emitted three existing `@MockBean` removal/deprecation warnings, plus a JVM class data sharing warning. The Gradle log does not state how many backend tests executed, so no test count is inferred. No failed tests reported.
- Prior user-provided frontend rerun at `e83d570`: **101/101 suites and 708/708 tests PASS**; user-reported frontend production build previously succeeded with warnings.
- Verified automated-test stage passed on these commit versions. **Database schema preflight, safe backup, manual `saved_place/review.created_at` migration, real local backend/browser, review R2 media and 30-day aggregation remain pending.** Do not start with default `JPA_DDL_AUTO=update` against valuable data. The timestamp migration is not automatically applied or approved here.
- Next proposed action is READ-ONLY MySQL preflight of target schema, created_at columns and index existence, followed by backup/restore validation and explicit user approval before any DDL. Do not mark V14 browser integrated/completed on test success alone.


### V14 local MySQL READ-ONLY schema preflight (2026-10-20)
- User located `mysql.exe` at `C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe` and successfully connected interactively to local `127.0.0.1:3306` as `root` targeting `noman_go`. Database reports MySQL **8.4.11**, `DATABASE()=noman_go`, `@@port=3306`, `@@hostname=User`.
- `information_schema.COLUMNS` returned **zero rows** for `saved_place.created_at` and `review.created_at`.
- `information_schema.STATISTICS` returned **zero rows** for `idx_saved_place_created_at_place` and `idx_review_created_at_place`.
- These checks establish no target-named column/index conflicts but do not independently confirm table existence, engines, other schema dependencies, or backup health. Further read-only table/engine inventory is needed.
- **No DDL, DML, migration, backup creation or backend restart has occurred in this verification turn.** Before any `ALTER TABLE`, inspect `information_schema.TABLES`, create and verify a usable backup, and obtain user approval. Avoid JPA `update` default against valuable data.


### V14 local DB tables and logical backup verified (2026-10-20, 18:21 KST)
- User's read-only `information_schema.TABLES` query confirmed both `review` and `saved_place` EXIST in `noman_go` and use **InnoDB**.
- Earlier read-only preflight confirmed both `created_at` columns and both planned `idx_*_created_at_place` indexes were absent.
- User ran MySQL 8.4 `mysqldump.exe` with `--single-transaction --quick --routines --triggers --events --no-tablespaces --set-gtid-purged=OFF --databases noman_go`; process completed with exit code 0.
- Local SQL backup generated outside the repository in `nomango-db-backups`, timestamp `20261020_182138`, length **235519 bytes**, SHA-256 **A6A76965F764535FCB1D50608014AB9BBFC2465D956CF91C38C5FAD2C9709A88** (hash reported by user; not independently rehashed here). No database writes or schema changes were performed by assistant.
- Backup existence/hash alone do **not** prove restorable validity. Because dump includes `--databases noman_go`, never replay it into the original server for validation. Preferred next action: inspect whether separate isolated MySQL/Docker restore target is available, validate restore there, then seek explicit user signoff for the manual migration. `JPA_DDL_AUTO=update` against source remains disallowed pending schema approval.


### V14 restore validation: Docker MySQL 8.4 isolated logical restore succeeded (2026-10-20)
- Docker engine and client 29.7.2 available. User's existing `rehearsal-postgres` container remained active and untouched.
- User checked the saved SQL file SHA-256 against the previously recorded expected digest, then launched independent `nomango-restore-test` from `mysql:8.4` with `--network none` and no port publishing or bind mounts. Container MySQL readiness check succeeded.
- User copied `noman_go_20261020_182138.sql` to the container and executed `mysql -uroot < /tmp/noman_go_backup.sql` inside it. Restore returned exit code 0.
- Restored isolated `noman_go` contains **12 tables, 2 `review` rows, 8 `saved_place` rows**. The `SELECT DATABASE()` result was NULL because the diagnostic connection did not select a default schema; all data queries explicitly referenced `noman_go`.
- This confirms SQL import success and access to sample tables, **not yet full row-by-row or source/restore parity**; source DB row counts and table count were not reported in this step.
- Neither original Windows MySQL nor any other Docker container was modified by the SQL restore. No real `created_at` migration has run. Next: source/restore count parity, sandbox-only migration dry run, explicit approval before source DDL and JPA startup. Keep `nomango-restore-test` until tests finish.


### V14 Docker-restore vs original DB row-count parity (2026-10-20)
- User executed READ-ONLY counts against original Windows `127.0.0.1:3306/noman_go`: **review 2 rows, saved_place 8 rows, total tables 12**.
- These three measurements exactly match the independent Docker `nomango-restore-test` restore results (**2/8/12**).
- Restore and key-count validation completed, but not full row-level parity checks or sandbox migration trial. Neither original DB nor rehearsal Postgres was changed by these inspections. Next: dry-run approved timestamp SQL only on isolated `nomango-restore-test` with explicit container-identity guard; verify 2 nullable columns, both indexes and retained record counts. Separate user approval is still required before any original DB DDL.


### V14 isolated Docker migration trial: SQL execution succeeded, postcheck command misquoted (2026-10-20)
- User confirmed `nomango-restore-test` identity `none|mysql:8.4|true` and copied `backend/docs/sql/2026-10-20-home-engagement-timestamps.sql` to `/tmp/home_engagement_migration.sql`.
- User ran `docker exec nomango-restore-test sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysql -uroot noman_go < /tmp/home_engagement_migration.sql'` with exit code zero and the success guard printed `Docker 테스트 DB 마이그레이션 성공`. This applies the migration ONLY to the isolated Docker restored database; the original Windows MySQL is unchanged.
- The subsequent PowerShell here-string passed through `docker exec ... sh -c '... mysql -e "$1"' sh $checkSql` led to MySQL CLI usage/help output instead of query tables because multiline SQL argument forwarding was unreliable. Therefore **schema columns/indexes and unchanged row counts are not yet post-migration verified**. Do not re-run DDL; run only read-only validation via a copied ASCII `.sql` file and stdin redirect in the Docker container.
- Original source database migration still requires explicit approval after isolated validation. The original 2 reviews, 8 saved-place records, 12 tables and backed-up dump remain the last known source observations.


### V14 Docker-only schema migration postcheck PASS (2026-10-20)
- User reran only a read-only postcheck against isolated `nomango-restore-test` (`--network none` MySQL 8.4) using a temporary ASCII SQL file copied into the container to avoid PowerShell multiline-argument quoting issues.
- Post-migration row counts: `review_count=2`, `saved_place_count=8`; all **2 existing review rows and 8 existing saved_place rows retained**.
- Legacy timestamps: `old_reviews_without_date=2`, `old_saves_without_date=8`. The nullable columns `review.created_at` and `saved_place.created_at` are both visible as DATETIME, `IS_NULLABLE=YES`, and both planned indexes `idx_review_created_at_place` and `idx_saved_place_created_at_place` are present.
- MySQL query completed with exit code zero. This closes the isolated restore and DDL dry-run validation; it does not prove live application integration or entire-row parity beyond the checked counts.
- **Original Windows MySQL `noman_go` is still unmigrated**; no production source DDL executed. Before source migration, confirm user authorizes target schema changes, ensure the verified backup remains secure/current (back up again if live data changed), reconfirm target schema and default JPA update protection, then apply only planned DDL. Keep Docker test container until source verification is complete; no automatic deployment.


### V14 local schema DDL explicitly approved; awaiting user's execution result (2026-10-20)
- User explicitly approved promptly applying the two `created_at DATETIME(6) NULL` columns and two named indexes on the original **LOCAL** Windows MySQL `127.0.0.1:3306/noman_go`, then resuming UI/UX implementation. Scope excludes other schema changes, data deletion, and deployment.
- Assistant supplied safe Windows PowerShell commands: stop NomanGo backend, create a **fresh mysqldump** outside repo, abort unless successful/usable; perform read-only DB/table/column/index collision guard; execute the checked-in `backend/docs/sql/2026-10-20-home-engagement-timestamps.sql` only when guard returns READY; then run read-only postcheck. **No claim of actual source migration until the user supplies successful execution output.**
- Independent Docker test `nomango-restore-test` already confirmed schema/index creation and preserved 2 review + 8 saved_place rows; keep it for now. Remember MySQL DDL auto-commits; a failed partial execution must be inspected, never blindly retried.
- After verified original migration, start backend only with `JPA_DDL_AUTO=validate`, verify live APIs/30-day favorites+review semantics and authenticated MyPage/R2 browser paths. V12.3 Home visual baseline is user-approved; avoid unrequested visual changes. V14 mobile/browser integration and media diagnostics remain prioritized, automated Jest/Gradle already green.


### V14 approved LOCAL MySQL migration: postcheck PASS (2026-10-20)
- The user supplied a successful read-only post-migration SQL check against original **Windows MySQL `127.0.0.1:3306/noman_go`**, not the Docker trial.
- Original `review` rows: **2**, `saved_place` rows: **8**. All existing timestamps remain NULL: `old_review_nulls=2`, `old_save_nulls=8`.
- Both `review.created_at` and `saved_place.created_at` exist as **`datetime(6)` and nullable YES**; both `idx_review_created_at_place` and `idx_saved_place_created_at_place` indexes exist. MySQL postcheck returned zero exit code.
- This confirms the four approved schema additions are present and the checked original record counts are preserved. The last approved DDL's own execution transcript and newly generated backup path/hash were not included in this message; do not claim independent inspection of those items or full row-level equality.
- **Local DB schema step marked VERIFIED; runtime backend/JPA `validate`, fresh post-migration API reads, real newly timestamped favorites/reviews, photo/R2 and browser/mobile UX remain pending.** Do not claim production deployment or that demo ranking records are real.
- Next: pull feature branch `feat/destination-place-model`, run backend using current local configuration with `JPA_DDL_AUTO=validate` (never default `update`), read `GET /api/home/rankings`, and proceed to real MyPage/browser UX test matrix. Keep Docker trial until integrated checks complete.


### V14 live local home ranking API GET first pass (2026-10-20)
- User invoked `Invoke-RestMethod http://localhost:8080/api/home/rankings | ConvertTo-Json -Depth 8` against their currently running localhost backend. The request returned parseable JSON: `cities` contains **2 ranks** (`tokyo` with `tripCount=1`; `hong-kong` with `tripCount=1`); `hotPlaces=[]`; `windowDays=30`.
- Empty hot places are consistent with all 2 existing review and 8 existing saved-place records having NULL `created_at` immediately after migration; a new legitimate favorite/review must be observed before the 30-day aggregation is marked validated.
- PowerShell displayed garbled/non-Korean `name` and `countryName` strings (`ëì¿`, `íì½©`, etc.). Whether this is a Windows PowerShell HTTP decoding problem or source/API data issue **has not been proven**. Next use a byte-based explicitly UTF-8 decoded request and, only if still broken, inspect DB destination name/HEX with read-only SQL. Do not mutate data or auto-fix encodings.
- API response establishes HTTP/API reachability but no `bootRun` log was supplied and does not independently prove `JPA_DDL_AUTO=validate` startup. Browser/Home/MyPage/R2/mobile UX checks remain pending; user wants to resume these promptly without changing approved V12.3 Home look indiscriminately.


### V14 ranking JSON Korean text proven valid via explicit UTF-8 decode (2026-10-20)
- User fetched `http://localhost:8080/api/home/rankings` via `System.Net.WebClient.DownloadData`, decoded response bytes using `[System.Text.Encoding]::UTF8.GetString($bytes)`, then `ConvertFrom-Json`. Output returned **tokyo / 도쿄 / 일본 / 1** and **hong-kong / 홍콩 / 홍콩 / 1** with Korean text intact.
- Earlier garbled `Invoke-RestMethod` / `ConvertTo-Json` output was due to the prior Windows PowerShell decode path, not proof of corrupt DB/API names. **No DB correction or backend encoding patch warranted.**
- Live API still exposes 2 real city rankings and 0 hot-place ranks following fresh nullable timestamps; a real new favorite/review and actual UI/browser regression remain unverified. Respect the user-approved Home V12.3 design while checking responsive layouts and MyPage interactions.

### V14 post-live API browser-requested UI/UX fixes (2026-10-20)
- User confirmed UTF-8 Korean city names over live API, then reported seven frontend issues: boarding-pass notch too thick; rail mouse drag selected text; one trip card left uncentered; fewer than ten real cities/zero hot places left preview incomplete; search sort icon lacked visible current-state text; favorite state lag/success toast caused flicker in saved/recent places; folder rename's large separate pencil and popup were visually poor.
- Source edits committed to **`feat/destination-place-model` only**: thin clipped notch outline matching card 1px border; center a single ticket; disable native text/image drag on rails and raise drag threshold; show non-numeric **샘플** city placeholders and explicit synthetic hot-place examples alongside genuine ranks without forging DB activity; add 11px search sort label to left of icon; optimistic heart presentation gated by server read-back (definite error rolls back, uncertainty remains surfaced) with all favorite-success banners suppressed; refresh folder like counts after verified mutation; replace separate pencil modal with accessible inline title rename, hover pencil, click/Enter save and Escape/cancel while folder icon/chevron still navigate.
- Matching regression test sources in `Home.test.jsx`, `Search.test.jsx` and `profileFlows.test.jsx` updated. **Post-change Jest suites, production frontend build, visual border/drag acceptance, mobile layout and authenticated save/rename browser checks are NOT RUN yet.** Earlier 708/708 PASS is a baseline only, NOT proof for this patch. Backend and DB schema unchanged in this UX pass.
- Pending validation: user pulls branch, runs targeted/full Jest + build and checks browser behaviors at localhost. Follow any failed test with feature-branch-only source repair; do not mark UX complete yet.

### V14 최신 Jest 실패 4건 정합성 수정 및 DIRECT 워크플로 승인 (2026-10-20)
- 사용자는 패치 다운로드/적용 대신 **ChatGPT → 지정 GitHub 기능 브랜치 직접 커밋 → 사용자 로컬 pull/테스트·브라우저 확인 → 사용자 수정/승인 피드백 반영** 루프로 변경하도록 명시적으로 요청했다. 프로젝트 한정 규칙은 `AGENTS.md` / `docs/PROJECT_RULES.md`에 기록한다. `main` 병합이나 배포를 허가한 것은 아니다.
- 최신 UI/UX 일곱 건 반영 이후 사용자 로컬 Jest 로그: **97/101 suites, 705/709 tests passed; 4 failures**. 실패 파일은 `profileFlows.test.jsx`, `availableActions.test.jsx`, `PlaceSavingFeedback.test.jsx`, `Home.test.jsx`. 같은 시점 `npm run build`는 **Compiled with warnings / 성공**. 브라우저 수동 QA는 미확인.
- 회귀 테스트 소스의 기존 가정 네 가지를 현재 승인된 화면 계약에 맞춤: 일반 폴더 **제목=인라인 이름 변경 / 화살표=폴더 열기**, 성공 좋아요 배너 **미표시(오류는 표시)**, 3중 복제 핫 장소 레일에서 슬라이더 0/100%는 **중앙 그룹 경계**. 소스 변경은 이 네 테스트 파일뿐이며 제품 컴포넌트 및 DB는 변경하지 않음.
- 이 기록의 테스트 수정은 GitHub **소스 커밋 단계만 완료**. 변경 후 새 로컬 Jest 전체/빌드/브라우저 검증은 **NOT_RUN**이며 사용자의 pull 이후 실제 로그로 상태를 다시 갱신한다. 이전 빌드 성공은 이번 커밋 후 빌드의 증거가 아니다.

### V14 browser UX follow-up — direct feature-branch source update (2026-10-20)
- User's manual browser review after local 101/101 Jest suites and 709/709 tests PASS / frontend build PASS (with warnings): notch stroke mismatch, ticket visually not centered, unwanted sample badges/headings, folder rename hover range too broad, clicking folder whitespace should navigate, heart updates flicker within folder cards.
- Source correction: share notch mask/stroke geometry and lock footer height, center-snap ticket rail with symmetric gutters; remove visible preview labels and headings, restore numbers 1~10. When editorial fallback content fills slots, headings describe **travel destinations/recommendations** rather than falsely claim measured popularities; genuine API ranks are still first and synthetic counts are never shown as real engagement or written to DB.
- Folder card blank background is an accessible open button while title is content-width-only rename trigger, including keyboard focus. Persist last confirmed engagement counts and sorted card list through a favorite post-write refresh to prevent temporary unmount/flicker.
- GitHub commit only at this stage: changed frontend logic/CSS/Jest expectations and state documentation. **Post-change local Jest/build/browser QA NOT_RUN** pending user pull and test. No backend, DB, main, deployment, or data modification.

### V14 direct feedback follow-up: stale Jest assertion after notch CSS revision (2026-10-20)
- User confirmed a clean fast-forward pull to `be469456`. Post-commit frontend Jest: **100/101 suites PASS, 709/710 tests PASS**, one failure in `Home.test.jsx` checking deleted CSS comment `True transparent cutouts`. Because of fail-fast, **production build NOT_RUN**; browser QA remains NOT_VERIFIED.
- Fix replaces comment text assertion with actual left/right notch radial-mask CSS assertions. No product component, backend, data, or DB changes in this correction.
- New Jest/build success must be established by user local rerun after pulling this commit; do **not** mark PASS until that log is received.

### V15 — Upcoming and Past Trips UI implementation (2026-10-20)
- User approved implementing the /schedule and /mypage/past-trips pages first, with bi-directional navigation, no undated *tab*, and a list-only delete/hide action on each. Subsequent route creation/result screen design is deferred until after user reviews these pages. Small V14 polish items are intentionally held for later batch review.
- Upcoming page: prominent closest/current trip, chronologically sorted remaining trips, compact plus/create action, past-trips entry. Past-trips page: calendar-end-date classification (not proof that the travel occurred), year grouping, newest first, shared responsive card and return navigation.
- Existing GET /api/trips and route-result linking are preserved. Invalid legacy/no-date server records, if any, remain visible under a fallback date-verification section; there is no undated navigation tab.
- Important: the current backend offers a **permanent DELETE** but no archive/hide API or schema. The requested **list delete** therefore uses a reversible, account-scoped, **browser-local** hidden-ID list that filters only these two pages. Explicit confirmation explains the server trip and places are **not deleted**. Hidden entries are recoverable using the hidden-items section. This preference **does not sync across devices/browsers**, nor remove trips from Home or other APIs. Server-backed archive requires separate approval and API/data contract.
- React front-end Jest regressions were added for closest trip, past year groups, navigation, hiding/restoring, and stable account scoping. Source commit is ready for user to pull and run. **Post-change Jest/build/API/browser NOT_RUN** in this environment; do not extrapolate from previous 709/710 test log.

### V15 Jest mock-mode login return assertion adjustment (2026-10-20)
- User locally verified fast-forward to `ad745c9`: 101/102 Jest suites and 714/716 tests passed. The only two failures were Google/Kakao social login return-flow tests expecting old `다가오는 일정` heading after return to `/my-schedule`. The rendered new heading was `내 여행 일정`, and both tests kept their explicit location and OAuth-state assertions.
- This follow-up updates only the stale heading assertion in `frontend/src/mocks/mockMode.test.jsx`. Product behavior, login route, trip data, DB, and backend remain unchanged.
- Post-follow-up Jest and production build: **NOT_RUN** until local validation; previous command stopped before `npm run build`.

### V15.1 — ticket-card design review implementation (2026-10-20)
- User approved two-screen boarding-pass wireframe, requested preserving **global fixed header and bottom navigation**, compact ticket sizes and common widths, in-paper airplane take-off on mouse hover, and a past-ticket **torn single-paper edge without the detachable stub**. User also explicitly prefers genuine itinerary deletion to the previous local-only hiding.
- Updated shared TripListCard / CSS: normal & featured upcoming tickets share the same shell, width and compact height (featured uses a subtler color/status emphasis), small photo only if available, minimal name/date/location; right flight panel clips take-off animation to the paper on fine hover/focus and disables motion under reduced-motion; past tickets have no right-side flight stub, use a jagged edge and a subtle arrow; small independent trash controls avoid nested buttons.
- Both list views now use existing authenticated `DELETE /api/trips/{id}` with permanent-delete confirmation warning about loss of trip and linked places. A successful DELETE removes the card from local UI; failed/uncertain DELETE is not auto-retried. The **browser-only hidden ID workflow is superseded**, and no schema or new API was introduced. Previously locally hidden trips return to normal lists unless permanently deleted.
- Added/updated Jest coverage for destructive-delete success, cancellation, error, and static card CSS. Source change committed to feature branch only; **local Jest/build/browser still NOT_RUN** until user's pull and validation. Previous V15 `bcf499b`: 102/102 suites, 716/716 PASS and build PASS with existing warnings.

### V15.2 — boarding-pass rework and edit-mode batch deletion (2026-10-21)
- User rejected V15.1 as unlike the attached boarding-pass reference (awkward plane icon, no clear ticket on past page, disconnected plus button, in-card trash). Explicit instruction: **implement directly on GitHub feature branch, no intermediate specification**.
- Replaced shared upcoming card with a recognizable two-part boarding pass: left status/name/dates/location and right perforation, proper top-down airliner silhouette and barcode; four transparent notch cutouts; the plane takes off only within its clipped field on fine-pointer hover; reduced-motion users have no animation. Featured/upcoming share consistent dimensions; no internal '일정 보기' CTA.
- Trip progress label is D-n before departure, **1일차 on start date**, 2일차 onward through the inclusive end date, then '완료'. All upcoming tickets display the label, not only the featured one.
- The top-right + control now shares a horizontal title row with '내 여행 일정'. On the **가장 가까운 여행 section heading** sits '편집/완료', not in the page header. '날짜 확인 필요' provides edit control only when it is the only populated section.
- Archived trips use a clearly marked used boarding pass with torn entire right edge, subtle 'BOARDING PASS · USED' and stamp, no separate detached stub or in-card delete icon. '지난 일정' heading contains its own edit control.
- In both pages, **edit mode selects cards without navigating**; a bottom floating count-aware '삭제하기' control (above fixed navigation) requests one confirmation and invokes the existing authenticated DELETE sequentially for selected trips. On success, cards disappear. On cancellation/failed or uncertain write, no automatic retry; partly completed batches retain the remaining selection for review. No DB schema changes or actual user records deleted during this code commit.
- Frontend test updates cover travel-day labeling, edit selection, cancellation, batch deletion, failure, and historical ticket structure; **GitHub source committed only; local Jest/build/browser still NOT_RUN until user pulls and runs tests**. Previous HEAD `651f58f` had not been revalidated by user in this session. Existing shared fixed header/footer unchanged.

### V16.0 — recommendation discovery versus trip destination selection (2026-10-21)
- User-approved scope: split `/recommend` from new `/route-create/region`, use photo-filled full-width horizontally wide destination cards with white bottom-left name + short adjacent travel tagline for recommendation discovery; clicking still navigates to destination exploration. Added distinct region screen based on the former compact 2-column recommendation chooser; only one representative city may be selected. No "1곳 선택", "선택 완료", check status text or decorative check above the button. Only a floating **다음** action rises above fixed bottom navigation after selection.
- `/route-create` now renders a dedicated range-date calendar; dates are stored only as an account-scoped tab session draft, not immediately sent to the server. `/route-create/region` requires that draft, queries real destination catalog, and only on pressing Next uses the existing owned-trip create API, then navigates to `/route-result?id=<saved id>`. A follow-up redesign will replace the old results page and add `/route-edit?id=`; **neither of those UI redesigns is claimed complete here**. Old generation component source remains temporarily for existing isolated tests/logic during migration but is not mounted on the create URL.
- The destination catalog DTO has no coordinate fields. A new V16 empty trip therefore POSTs the *actual selected destination name and explicit null latitude/longitude*, supported by nullable Trip DTO/entity columns; frontend trip request validation accepts both-null coordinates and rejects invalid/half-null pairs. No fake Seoul map location or invented city coordinate. Existing callers without explicit null still use their previous contract for compatibility.
- Destinations now have dedicated Commons photo pages (with credit links) instead of arbitrary Place photos; no image results in a neutral background, not an unrelated location. The work does not change backend endpoint contracts, DB, main, deployment or existing trip records.
- Frontend tests added for calendar selection/draft isolation, single selection/Next behavior, save transport with null coordinate pair, unknown-write handling, and responsive presentation. **After-commit Jest/build/real API/browser tests NOT_RUN; local validation required.** V15 small visual issues remain deferred, and V16 route-result/edit full redesign is next.

### V16.0 follow-up — local Jest regression diagnosis and correction (2026-10-21)
- User's local PowerShell `git pull --ff-only` fast-forwarded `b00154f -> ad9b546`. Full frontend Jest result: 107 suites total, **104 pass/3 fail**, 731 tests total, **728 pass/3 fail**. `npm run build` did **not execute** because the wrapper stopped on Jest failure.
- Fixed: (1) previously photo-less Busan test now validates the newly registered dedicated city hero, no Place photo reuse, Commons credit and image-error fallback; (2) region selection success marks the owning account as committed before clearing its date draft, preventing an intervening React re-render from redirecting to `/route-create` before `/route-result?id` navigation; (3) exact '다음' button accessible name is used rather than a regex also matching '다음 달'. Timer cleanup added to calendar regression.
- Do not claim these pass until user's next local Jest/build run. No backend/DB/data changes; only React JSX and regression tests/docs. Source commit uses direct GitHub feature-branch mode.

### V16.1 — date navigation, anchored Next controls, recommendation typography, and visible save failures (2026-10-21)
- User requested: recommendation card city name larger top-left with one-line appeal bottom-left; date title tap to month picker, year title tap to 12-year-group picker, easier-to-read selected date text, no initial jump of date Next, more visible region Next, and diagnosis of region-to-detail navigation not working in a real browser despite Jest passing.
- Date screen now renders a three-level day/month/year picker. Both date and region Next controls render into `document.body` using React portals so their fixed viewport positions are not altered by the shared route entry transform. Date range is a high-contrast paired departure/arrival display; the button is mounted from the start (disabled until both dates). Region Next is larger and more contrasted, and server errors (including an unresolved-write warning with no automatic retry) appear **directly above that fixed button**, not underneath a long destination list.
- Known source behavior: the current `/route-result?id=` UI handles a confirmed newly created trip with zero place records via a standalone empty-trip message; V16 result/edit redesign remains pending. The user has not provided a network response or browser console from the failing local POST, so its exact server-side cause is **not confirmed**. The UI now surfaces relevant non-sensitive error information instead of silently appearing stuck.
- New regression tests cover date->month->year picker, year paging, anchored portals and visible server failure. **Source committed only; after-change Jest/build/browser/API verification NOT_RUN** until the user pulls and runs local tests.

### V16.2 — creation header consistency, fresh date entry, subtle Next and safe write reconciliation (2026-10-21)
- User screenshot/browser feedback: the global header inconsistently showed `경로 만들기` on date selection and the brand wordmark on /route-create/region; date selection was restored when reopening a new trip; Next carried an unwanted arrow; the region action was too large and blue instead of small white with subtle blue halo/sky hover. Region Next showed an uncertain-save warning. User's local run on prior HEAD `048fb061` had **106/107 Jest suites, 736/737 tests PASS**; failing test expected a definite error for HTTP 500, while shared safety policy correctly classified 5xx writes as uncertain; build did not run due wrapper stopping at Jest failure.
- Updated both creation steps to use **일정 만들기** in the shared fixed Header; legacy optional route optimization is not implied. TripDatePage always opens with empty dates, removing an abandoned account-scoped session draft on fresh entry; draft is saved only when tapping Next and used on region step. Removed Next arrow. Region Next is compact 48px white with soft blue border, faint halo and animated sky-blue hover (reduced-motion compliant).
- New verified-save path: before POST `/api/trips`, read user's current owned trip IDs (GET); do not POST if baseline read fails. On confirmed POST response with valid positive ID, navigate as before. On lost/uncertain POST response (network, 5xx, invalid success body), **read GET /api/trips only**, then navigate only if exactly one previously unseen trip has the same verified title/destination/startDate/endDate. Never retry the POST automatically or confuse older same-detail trips; if still unconfirmed, show HTTP status (when known), keep write blocked, and offer schedule list. Non-uncertain client 4xx failures remain retryable after user action.
- New regression tests cover header consistency, reopening date step blank, arrow removal, write reconciliation, uniqueness/no duplicate retries, baseline read failure and status-specific messages; existing HTTP 500 test corrected to match established uncertain-write policy.
- **Actual browser POST failure HTTP status/server exception has not been provided** (the user's screenshot shows a subsequent GET /trips 200 only, which is not proof of POST success). DB schema changes are not authorized; this change is frontend-only. Local Jest/build/real API tests for new commit are NOT_RUN until user's local validation.

### V16.3 — null coordinate HTTP 500 server bug fix (2026-10-21)
- User supplied Chrome Network request/response screenshots: `POST http://localhost:8080/api/trips` with `title: "홍콩 여행"`, `destination: "홍콩"`, `startDate: "2026-10-26"`, `endDate: "2026-10-29"`, `latitude: null`, `longitude: null` returned HTTP **500**, generic Spring response `{"status":500,"error":"Internal Server Error","path":"/api/trips"}`. A separate GET /api/trips succeeded. These screenshots do not contain the backend stack trace.
- GitHub code inspection revealed a concrete crash in `TripResponseDto(Trip)`: assignment of nullable `Double` fields to primitive `double lat/lng` auto-unboxed `null` and threw `NullPointerException` when creating or listing empty-coordinate trips. `TripService.createTrip` constructs this DTO directly after `save`, within a transaction. The user-observed 500 is therefore explained by a definite code defect, though no runtime stack trace was captured.
- Fix: retain `Double` coordinates in the response constructor; if either is null, return `mapType = null` and `routeUrl = null` (no invented Seoul coordinates or Google Maps location). Both non-null coordinates preserve current Kakao/Google selection and link generation. No DB migrations, existing records, service auth, or frontend files touched.
- Added JUnit regressions for both-null and half-null coordinates, domestic/overseas non-null links, service creation with null coordinates, and listing a previously saved null-coordinate trip.
- GitHub feature-branch source commit only; **backend JUnit and local integration/browser validation NOT_RUN** at commit time. After pull, run `./gradlew test --tests "com.nomango.nomango.dto.TripResponseDtoTest" --tests "com.nomango.nomango.service.TripServiceCreateTest"` under backend, then restart backend, retry one new trip, inspect POST status and saved ID. The database constraints must be checked only if 500 persists with a stack trace; no schema modification authorized here.

### V16.4 — dedicated trip detail, list/day-button switch and visible route optimization (2026-10-21)
- User approved the interactive mobile itinerary summary, with **경로 최적화** as the primary action (NomanGo identity), **지도 보기** as a distinct secondary button (full map UX deferred) and **편집하기** (standalone edit UI deferred). Two itinerary viewing modes: all days consecutively in a vertical list for short trips, or horizontal scrollable day buttons for long trips. On user feedback, removed the extra `일정 보기` heading and neighboring day-count label; the view switch is only `목록형` (thin-line list icon) and `버튼형` (thin-line 2×2 grid icon).
- `/route-result?id=...` now routes to new `TripDetailPage.jsx` under RequireAuth; existing 2,565-line `RouteResult.jsx` source is preserved **unmounted** for legacy tests and later map migration. Shared App global header/footer remain; header title is now `여행 일정`, header trash/share actions removed from this route, consistent with prior edit-mode deletion from schedule list. The old header-deletion tests were superseded by a no-inline-delete/header regression; V15 suite still tests destructive deletion in schedule lists.
- New read-only day model comes from owned backend trip and trip-place records and optional per-day server timeline. Does not inject demo places/times and never renders fake maps. Includes all days, even empty ones. Starting mode list for fewer than eight days, day buttons for eight or more, and user can switch freely; horizontal tab strip remains scrollable for a 15-day trip. Loading/invalid/error states are explicit.
- Optimize CTA works against authenticated existing backend `POST /api/trips/{id}/days/{day}/optimize`: choose an eligible day, confirm destructive reorder first, send at most one POST per click, GET exact persisted order to confirm, then refresh owned trip and timeline. 5xx/network uncertainty blocks automatic retries. Day requires at least two places and an actual saved trip origin coordinate **or** an explicit day start point. For eligibility, TripResponseDto now adds nullable latitude/longitude fields (backwards-compatible response-only extension). Never invent Seoul coordinates. Map/edit secondary buttons explicitly state those screens are scheduled next; do not claim their navigation is implemented.
- Added frontend unit/RTL tests for view defaults, true stored order, 15-day navigation, empty trips, optimize success/unknown, header context; backend DTO regression verifies nullable & actual start coordinate exposure. No DB migrations, data mutation during code commit, main branch changes or real optimization calls.
- **GitHub source commit only; new Jest/build/JUnit/browser tests NOT_RUN** until user pulls. User confirmed V16 trip creation works prior to this change. V16.5 edit page and V16.6 map view remain follow-ups.

### V16.4 detail refinements — per-day add entry and inline title rename (2026-10-21)
- Final user feedback: put a '+' at the day card top-right, move the 'N곳' count next to the date, and allow tapping the trip title for inline save/cancel editing. No other layout changes requested.
- '+' and empty-day CTA identify the day, but currently show a V16.5 editor notice instead of navigating to unimplemented /route-edit. Do not claim this editor exists.
- Authenticated PATCH /api/trips/{id}/title validates the 1–100-character trimmed title, checks trip ownership and changes only the title. The detail screen confirms with an owned GET; uncertain writes are never automatically retried. Dates, region, and nullable coordinates are preserved.
- GitHub code commit only; Jest/build/JUnit/API/DB/browser results remain NOT_RUN until execution evidence.

### V16.5 — 실제 일정 편집·최적화 화면 1차 구현 (2026-10-21)
- 사용자 지시: 채팅 UX 시안 작업을 중단하고 GitHub feature branch DIRECT 구현으로 전환. 원본 여행 일정은 최적화안 미리보기·적용으로 변경하지 않도록 보호.
- `/route-edit?id=ID&day=N` 인증 페이지 구현: 상세 페이지의 '편집하기'와 일차별 '+' 진입, 실제 owned trip/place 조회, 날짜 선택, 장소 검색/저장 폴더에서 추가, 같은 날 순서 드래그 및 기존 PATCH order 저장, 시작 장소 설정, 방문 시각·`이 시간에 꼭 방문` 고정 시간 PATCH, 메모 PATCH. 출발 시각/종료 희망 시각은 현재 브라우저에서만 보관. 편집 페이지에 체류·이동 시간 상세 설정은 노출하지 않음.
- `/route-optimize?id=ID&day=N` 인증 페이지 구현: 날짜 선택, 거리 기반 '빠르게 정렬', '꼼꼼한 최적화' 구간 UI. 출발·예약·종료 핀포인트 사이에 거리 삽입 비용과 시각 제약 추정으로 자동 배치, 순서 번호/구간 이동 드래그, 장소별 체류 60분 기본값 수정, 연결된 두 장소 이동 시간 직접 수정. 자체 3단계 거리별 시간 추정(도보/시내/장거리) 사용. Google 유료 Routes API **사용하지 않음**.
- '상세 일정 미리보기'는 간단한 Before/After 스위치: Before는 저장된 원본 방문 순서와 저장 방문 시각만, After는 예상 이동·체류·대기·고정 방문을 분 단위로 자세히 표시. 구간 시간 부족 경고는 구간 카드 하단에 두되 미리보기는 차단하지 않음.
- 기존 서버 `POST /api/trips/{id}/days/{day}/optimize`는 호출 즉시 원본 장소의 방문 순서와 arrivalTime을 변경하므로 **미리보기에서 호출하지 않음**. 브라우저 읽기 전용 최적화 계산은 기존 백엔드 최근접/고정시간 휴리스틱 아이디어를 재구현·확장한 별도 클라이언트 모델이며, 백엔드 TSP 엔진 재사용/전역 최적해 보장이 아님. 최적화안만 계정 범위를 분리한 browser-local localStorage에 저장하고 원본 서버 일정은 유지. 별도 서버 최적화 버전 관리/동기화는 미구현.
- `/route-result?id=ID`은 최적화안 없을 때 기존 '목록형/버튼형' 한글 버튼 유지. 최적화안 생성 이후 왼쪽 아이콘형 보기 모드, 오른쪽 '직접 만든 일정/최적화한 일정' 토글. 변경된 원본과 맞지 않는 최적화안은 stale로 표시하고 원본을 우선 표시. 상세 장소 주소 제거, 메모만 선택 표시.
- 현재 API가 제공하지 않는 **날짜 간 이동·특정 일정 장소 삭제·최적화 버전 서버 저장·별도 일반 방문 계획시각 필드**는 후속 백엔드 계약/데이터 작업 필요. 지도 전용 페이지도 여전히 미구현. 기존 백엔드 PATCH order가 일반 장소의 예측 arrivalTime을 덮어쓰는 제약은 추후 별도 사용자 지정 시각 모델로 해결 필요.
- 새 React 모델·페이지·CSS·단위/컴포넌트 테스트 파일은 GitHub 브랜치에 커밋. 순수 JS 모델에 대한 직접 실행 스모크(샘플 좌표/예약, HH:mm 파싱, 구간·시간표 계산)만 확인함. **프론트 Jest 전체/부분, npm build, Spring JUnit, 실제 HTTP/API/DB, 모바일 드래그/브라우저는 NOT_RUN**, 사용자 로컬 pull 후 검증 필요. 마이그레이션·운영 배포·기존 사용자 데이터 수정 없음.

### V16.5 UI follow-up — inline edit and direct place-detail links (2026-10-21)
- User rejected the standalone optimizer-like editor visual design. `TripDetailPage` now handles both normal detail and `/route-result?id=...&edit=1` in the **same mounted component and same summary/day-card/list-button layout**. Detail `편집하기` and per-day `+` navigate only by changing its query mode (without switching pathname); `편집 완료` returns to read mode. Legacy `/route-edit` URLs redirect into this canonical edit mode, preserving optional day/add.
- Both normal and editing place names link by real positive placeId to existing `/detail?id=...`, using the existing owned/public place detail API. Missing IDs produce non-navigable text; no fake detail. Back navigation returns to the current detail/edit query.
- The inline edit card uses a small icon trigger with compact visit time, fixed-time checkbox and two-row memo area, plus a single explicit save/cancel; editor's separate bottom optimize CTA and duplicate first-departure/last-arrival inputs have been removed. Original date-card `+` opens search/folder addition inside that same card. Day list/tab choice is shared with read mode. Cross-day move and per-stop delete remain pending server APIs.
- Fixed first-place drag bug root cause: previous front-end blocked reordering first item and server `updateVisitOrder` also rejected any change that moved the previous `isStartPoint` away from index 0. Server now atomically transfers start flag to the new first item if a start was already chosen; fixed reservation cannot be promoted to start. A separate authenticated `PATCH /api/trips/{tripId}/days/{day}/places/order/manual` uses validated owned-trip reordering without recalculating/overwriting entered arrival/departure times. Legacy order endpoint retains timeline recalculation. Inline UI uses new manual endpoint and verifies via GET.
- Added/updated backend regressions and frontend RTL/redirect test sources; **Jest, npm build, Gradle test, browser drag and actual API/DB remain NOT_RUN** until local check. No DB schema changes, deploy, or main update.

### V16.6 — 날짜별 장소 추가 전용 화면 (2026-10-21)
- 사용자 승인: 기존 일정 상세/편집의 일차별 + 버튼을 `/route-add-places?id=...&day=...` 인증 페이지에 연결. 하나의 장소 추가 화면에서 모든 날짜를 가로 버튼으로 선택.
- 여행 지역에서만 찾는 검색은 실제 서버 `getDestinationsApi` → 여행지 이름/코드 확인 → `getDestinationPlacesApi`의 여행지 소속 장소를 사용. 일치 여행지 없을 때 다른 나라 장소를 섞는 fallback 없음. 원래 추천/장소의 7가지 `PlaceCategory` 코드(LANDMARK,CULTURE,NATURE,FOOD,SHOPPING,EXPERIENCE,STAY)를 전체와 함께 표시.
- '내 장소에서 찾기' 단일 가로 스크롤: **내 숙소**(저장 폴더 전체에서 여행지와 일치하는 STAY 장소를 집계하는 독립 가상 보기) → **좋아하는 장소**(기존 FAVORITES system folder) → **모든 일반 저장 폴더**(실제 여행지 장소 개수 내림차순, 동점은 기존 순서). 폴더 중 여행지 일치 장소가 한 곳 이상 있는 경우에만 파란 윤곽선. 새로운 추천 정렬 알고리즘 없음. 나만의 장소 기능은 후속으로 연기하여 노출하지 않음.
- 장소 카드: 기존 PlacePhoto/실제 데이터, 장소명, 하트 수, 실제 리뷰 평균 별점 및 리뷰 수(없는 별점은 생략). 사진/이름 누르면 기존 `/detail?id=placeId`, 선택 버튼은 장바구니만 조작. 별점은 기존 engagement API에 `averageRating`을 추가하고 ReviewRepository의 그룹 평균 쿼리로 제공; 변경은 additive로 기존 좋아요·리뷰수 사용자는 유지.
- 사용자 선택은 일차별로 분리한 장바구니를 하단 고정으로 표시. 이미 그 일차에 등록된 장소 선택 방지. 기존 단건 `addPlaceToTripApi`를 선택 순서대로 순차 호출, 불확실한 쓰기는 중복 재시도 금지, 다른 일차의 선택은 세션 저장. 저장 성공 시 해당 일차의 `/route-result?edit=1`로 복귀. 장소 상세로 이동 후에도 저장한 날짜/카테고리/탭/검색어/선택 목록은 계정·여행별 sessionStorage에서 복원. 사용자별 개인 장소 생성·신규 폴더 생성/마이그레이션은 없음.
- 일차 카드 +와 편집 화면 하단 +에서 모두 전용 페이지 이동; 이전 인라인 장소 검색 패널 제거. 추가한 순서에 따른 앱 일차 목록을 서버에서 재조회하여 렌더링.
- 순수 모델에 대한 직접 JS 실행 스모크(지역 필터, 숙소·좋아요·일반 폴더 순서, 선택 일차 분리) 확인. 신규 Jest/RTL, 기존 테스트 수정 및 백엔드 집계 테스트 소스 추가. **Jest 실 실행, npm build, Gradle, HTTP/DB, 브라우저·모바일/스토리지 복원은 NOT_RUN.** feature branch GitHub 커밋만, main/DB/배포 미변경.

### V16.6 장소 추가 UI 후속 피드백 — 전체 기본값 / 단일 헤더 / 장바구니 슬라이드 (2026-10-21)
- 사용자가 로컬 `/route-add-places?id=2&day=1` 화면 스크린샷에서 공통 헤더+화면 내부의 중복 뒤로가기, 기본 '내 숙소' 진입으로 인한 빈 결과, 하단 네비게이션 뒤에 가려진 추가 버튼을 지적.
- 장소 추가 페이지 내 자체 뒤로가기/제목 헤더 제거; **앱 공통 Header**에서 `장소 추가` 제목과 뒤로가기 1개 사용. 뒤로가기는 현재 tripId와 day를 유지해 인라인 편집 모드로 복귀.
- `내 장소에서 찾기` 첫 칩과 초기 선택을 `전체`로 변경. 첫 화면부터 destination API로 확인한 해당 여행지 전체 목록을 보여주고, 이후 내 숙소/좋아하는 장소/관련 폴더를 선택해서 필터. 이전 실험적 세션 필터가 초기 화면을 덮어쓰지 않도록 picker sessionStorage 형식을 v2로 분리.
- `/route-result` ↔ `/route-add-places` 전환은 기존 하위 화면용 좌우 슬라이드 애니메이션을 재사용. 하단 일정 탭은 선택 상태로 유지.
- 선택 장바구니는 React portal로 루트 body에 렌더하여 route animation transform containing-block 문제를 피함. CSS에서 실제 footer 높이 `--footer-height` + safe-area 위에 위치; 0개 선택이면 aria-hidden/inert/visibility:hidden/pointer-events:none, 1개 이상 선택 시 340ms 아래→위 transition; 다시 0개이면 아래로 내려가 숨김. reduced-motion 설정 존중. CTA는 선택하지 않은 상태에서 보이지 않음.
- 관련 지역/카테고리/저장 API 및 후속 나만의 장소 보류 결정 유지. 테스트 소스: picker 기본 전체/장바구니 표시 전환, 화면 이동 방향 회귀 보완.
- **검증:** GitHub 기능 브랜치 소스 및 커밋 반영, 읽기 기반 정적 확인; Jest/npm build/브라우저 애니메이션 실제 확인은 NOT_RUN. 사용자 로컬 pull 이후 확인.

### V16.6/V16.5 edit-detail follow-up — deletion, review, and test repairs (2026-10-21)
- From explicit user iteration: detail day-header plus became **편집**, opening same /route-result inline edit with `?edit=1&day=N&open=first` and first stop's compact edit form already expanded. In edit, + remains; adjacent trash toggles day-specific multi-select checks at the right edge of place cards. Selected count > 0 animates a folder-style floating delete pill above fixed bottom nav; deselecting hides it. Tapping it requires explicit confirmation; editing only removes TripPlace associations, not Place or folder content. Start badge moved immediately below sequence circle.
- Detail timeline moves visit time to the left of sequence circle and puts a star to the right of place title; clicking star navigates to pre-existing /detail/review?id={placeId}.
- Place picker list shows pink heart counts and gold star with unified `★ 5.0(2)` / for zero reviews `★ 0.0(0)`. Unrelated folders are sorted after in-region folders, displayed with opacity and remain clickable. Highlighted blue folder borders removed. When review aggregate is unavailable, do not fabricate positive scores.
- New owned-trip transactional day-place deletion service: `DELETE /api/trips/{tripId}/days/{day}/places` body `{tripPlaceIds:[...]}`; checks all IDs belong to day before mutating, deletes set, reindexes remaining places without time recalculation. If start deleted, first remaining becomes start only when not a hard-fixed reservation; if hard-fixed, leave start unset. No new schema, no deletions to underlying places/folders. Mock backend gained matching endpoint and previously missing manual reorder parity.
- Uploaded Jest transcript reported **3 failed suites / 4 tests**, with two mock-mode tests stale and unauthenticated after route-result became a protected itinerary detail, one duplicate accessible select label in the place picker, and one optimization test using old segment aria label '구간 A' rather than actual '구간 1'. Tests adjusted to current product contract and new interactions (start badge, review link, first editor autoopen, checked delete/confirmation, rating display, service authorization/day scope).
- **Validation still NOT_RUN post-change:** Repo writes and static source review only. Jest, npm build, backend Gradle, browser mobile, actual authenticated API delete have not been executed here. The prior transcript's 4 failures are baseline, not the new post-change score.

### V16.6 shared place picker + day time toggle (2026-10-21)
- User-approved: detail-review shortcut is borderless with star and small '리뷰' text below. Per-day clock button sits by day title with adjacent circled ? help. Read-only time visibility animation collapses visit-clock column and shifts order number/connector left; stored times are unchanged. View changes preserve day toggle state. Reduced-motion preference disables transitions.
- Picker: replace bulky add button with icon-only plus that becomes a blue checked square using opacity/transform motion, with accessible pressed state. Selection now persists across changing the target day, with a trip/account-specific shared basket. The chosen day on submit alone determines the destination. Existing places on the chosen day are excluded from writes, but the checked selection stays present; session format v3 isolates this changed meaning from old per-day v2 drafts.
- Added/updated relevant pure-model and React component tests. Only frontend plus docs in this UX follow-up, no map implementation and no backend API changes.
- GitHub branch commit/source inspection only; post-change Jest/build/browser/real-API NOT_RUN. Previous failed tests belong to earlier baseline, not proof of current outcome.

### V16.6+ — multi-day place picker, time editing corrections (2026-10-21)
- Place picker My Hotels now includes destination-matching STAY places already included in ANY day of the current trip, even if they do not belong to a user's saved-place folder. Source remains an independent view, not a created saved folder.
- Place picker multi-select days: one or more day chips can be checked at the same time. The current trip-wide checked places are added to every selected day, with independent visitOrder append for each day. Duplicate Place IDs are permitted within the same day **after a previewed warning and explicit confirmation**. No preemptive disable for already-added places. The underlying Spring TripPlace add service already creates a new trip-place row rather than de-duplicating, but real DB constraints must still be checked on the user's integration system.
- After success, keep place picker open, refresh trip-place data, clear selected places and animate a short '일정 편집으로 돌아가기' CTA above the bottom navigation. It slides back down after 2 seconds or on outside click/scroll/day action. Ordinary Header back remains available after it disappears. No automatic navigation.
- Removed day-section prompt and adjacent destination hint; removed the long basket label. CTA stays compact with selection count. Shared selection and selected days use picker browser session version v4 (v3 meaning changed, so legacy draft excluded).
- Time editor: enlarged the native HH:mm control, added quick 09:00 / 12:00 / +30 minute inputs and explicit '시간 지우기'. Schedule PATCH now accepts clearArrivalTime and opt-in reorderByVisitTime. JPA entity time null and derived departure null cleared explicitly, and a changed time automatically reorders that day's rows stably (known clock ascending, missing last). If a start existed, it moves to the new first row; hard-fixed starts are now permitted in schedule, start selection, manual order and backend timeline/optimize flows. The detail page manual time label no longer falls back to a computed timeline for a cleared time.
- Both detail day-time '?' and editor fixed-time '?' now reveal tooltip on hover or keyboard focus (touch focus); no click-state needed.
- Changes include frontend picker/editor/detail, model, mock adapter, Spring DTO/service, backend/frontend test sources. Backend migrations, actual user data writes, production deployment, Google Maps loading are **not performed**. Google Maps JavaScript API is approved as a future selected-pins-only spatial overview, but requires separate approved browser key/billing and quota setup. No Places, Routes, Geocoding or TSP Google API use.
- Automated Jest, Gradle and build remain NOT_RUN in this remote-only editing session. GitHub commit alone is not test PASS.

### V16.6+ UX follow-up — selected days, edit-mode clarity, and visit-time spinner (2026-10-21)
- User local backend Gradle `test` transcript on 2026-10-21 15:16 KST reports **BUILD SUCCESSFUL**, following the 6856ba3 persisted Trip test-ID repair. This is user-executed backend evidence, not a new Gradle run after this frontend-only change.
- Place-picker: every day may be unchecked (including the last); no day means selection may continue but saving is disabled until a day is explicitly checked. Persist the empty checked-day list correctly. Places already in the currently viewed day show a faint check that is **not** an active basket selection; tapping makes an active blue check. On 'N곳 선택 완료', fresh trip-place data is read; warn about duplicates grouped by clearly emphasized day before writing. A confirmation does not authorize a newly changed duplicate set. The picker still allows explicitly confirmed duplicate visits.
- Detail/edit parity: both modes keep `경로 최적화` in its primary slot and `지도 보기` in the left secondary slot; right secondary switches between `편집하기` and `편집 완료`. Edit mode uses modestly tinted blue summary/day cards and a visible `편집 중` cue; detail content remains the same component.
- Inline visit editor: remove redundant '방문 정보' heading and old 09:00/noon presets; add -1시간/-30분/+30분/+1시간/시간 지우기. Native time wheel is replaced by 12-hour 오전·오후/시/분 segments with hover/focus arrow controls, pointer-hold delayed repeat and keyboard arrows. Empty +1시간 begins at 01:00, empty first hour/period at 오전 12:00, and first minute step at :01. The existing API continues to store **HH:mm**, not seconds; the user's ambiguous `12:00:01` example is not implemented as second precision without a separate contract decision.
- Fixed-visit help connects directly to '꼼꼼한 최적화'. Frontend source/test changes committed to the existing feature branch. **Post-change full Jest, npm build, actual browser input interaction, and integration/API validation are NOT_RUN**; Google Maps remains deferred.

### V16.6 follow-up — trip-wide delete, neutral cards and picker reentry (2026-10-21)
- Input evidence: user supplied local frontend Jest run (117 suites, 115 pass/2 fail; 818 tests, 816 pass/2 fail). Failures: duplicate accessible button name in TripPlacePickerPage.test.jsx (card vs floating basket), and 12-hour clock long-press repeat test seeing 01 instead of expected 03. Changes fix the scoped test query and compute repeated clock increments from the latest React state; mouse and touch hold fallbacks added. **Neither fix nor the new tests have been rerun locally in this assistant session.**
- Picker: initial target day(s) reset from the route day each time picker mounts, but the existing per-trip/account session draft still stores the source/category/query/selected place basket. When all days are unchecked, no faint existing-day checkmarks are shown; the extra '추가할 일차를 선택해 주세요.' hint is removed. Selection completion remains disabled until a day is checked; duplicate confirmation remains required when necessary.
- Edit view: restored neutral summary/day card surfaces, pale blue surrounding edit canvas, and removed the redundant drag/pencil hint under map. Every day-card trash toggle now controls one trip-wide deletion-selection mode. Entering the mode switches to list view so all days' checks are exposed; each trash shows '완료' and any '완료' exits without writing. The floating deletion CTA aggregates user-selected trip-place associations across days. No places are preselected. A per-day grouped confirmation precedes writes. Existing day-scoped authenticated deletion API is reused sequentially; fresh server association/day validation and readback guard against stale selection and partial/ambiguous failures. Base places and saved folder data must never be deleted.
- Frontend code/test changes committed to `feat/destination-place-model`. **Post-change Jest full suite, npm build, actual DB/API, and browser verification: NOT_RUN.** Production deployment/schema unchanged.

### V16.5 optimization page completion pass — 2026-10-21
**Scope:** `/route-optimize?id={tripId}&day={N}` only; no paid map/route API, no schema/migration/deployment and no mutation of original `TripPlace` via legacy optimize POST.

- Existing dedicated date-scoped quick/careful modes, booking pinpoints, automatic careful segment insertion, drag/drop, 60-minute default stays, user travel overrides, Before/After preview and browser-local optimized snapshot were confirmed in remote source.
- **Critical correction:** quick mode preview now explicitly ignores reservation fixed times/waits (`respectFixed:false`), matching its UI promise. Careful mode continues to calculate fixed bookings, waiting, expected lateness and end-time warnings.
- Quick nearest-neighbor route receives bounded 2-opt improvement; if the original itinerary has identical pinned start/end, it is a baseline candidate so direct-line distance is not worsened by the proposed quick route. This does NOT establish a globally optimal route or real-world transport time.
- Compare original versus proposed direct-line route distances before preview; preview summarizes estimated distance, estimated movement minutes and last arrival. Values come from provisional Haversine/three-band self-estimates, not Google Maps, official transit schedules or paid Routes API.
- Careful mode now has accessible per-place up/down controls and an explicit segment selector alongside existing drag/drop. Switching to quick and back does not discard unsaved careful segment positions; a new day/server source revision still resets the draft.
- Applying a preview remains explicit and browser-local, cannot be initiated from the `Before` view, and requires extra warning acknowledgment when careful results are late/overrun or quick mode skips fixed reservations. Estimated schedules crossing midnight say `다음 날` and show a warning.
- `sourceSignature` now includes coordinates and place name so revised source data invalidates stale browser-local optimized snapshots. Saved original itinerary (backend) continues unchanged. Cross-device optimized persistence and real map-based routing are **NOT IMPLEMENTED** and require separate contract/billing approval.
- Added optimization model + page regression tests for mode separation, metrics, 2-opt baseline, non-drag manual segment changes, warnings, next-day times, double confirmation, unchanged backend. **New Jest/build/browser not run within this assistant environment.** The last user Jest report preceded this feature: 816/818 tests passed, two failures, later code changes not yet verified.

### V16.5 optimizer detail UX + explainable segment timing (2026-10-21, user follow-up)
- **Header/selection:** optimizer now relies solely on the global header's dedicated `경로 최적화` title and back button to the current trip; the redundant in-page arrow and title are removed. The trip name and horizontally selected day pills were restyled. Mode descriptions match user-approved copy; separate colored icons distinguish quick and careful modes. When quick mode skips a hard reservation, a conspicuous pale-red `!` alert appears.
- **Time controls:** rename to `출발하고 싶은 시간`/`도착하고 싶은 시간`, show actual day departure/destination place names, remove `선택`, align panels, and reuse the identical three-part AM/PM/hour/minute clock arrow/hold component extracted from `TripInlineEditor`. Browser-local `tripDayTimePreferences` persistence remains; end time can be explicitly cleared.
- **Careful segments:** keep existing fixed-pin best-insertion algorithm, drag and accessible non-drag segment movement. Each segment shows editable from/to place dwell, each optional desired departure and desired arrival via the shared clock control; fixed reservation times **remain authoritative** and are not overwritten by user desired arrival. From/to middle pins are the same trip-place association (a dwell edit affects its adjacent segment). A final destination's dwell is displayed separately from its arrival timestamp; no downstream leg is affected. All new segment inputs affect the optimizer preview only, not source TripPlaces or DB.
- **186-minute diagnosis:** previous UI reported cumulative lateness at a fixed endpoint as if it were a shortage in only that segment. New `segmentBreakdown` separately shows departure-point stay, intermediate-place stay, estimated transit, optional departure waiting, usable window, intrinsic shortfall and any upstream inherited lateness. Exact historic Hong Kong M+/Man Mo numbers need original trip data to verify, not a guessed explanation. This model is still a provisional straight-line/three-band estimate, **not live routes/traffic**.
- **Editor:** disable server `reorderByVisitTime` when setting/clearing an arrival clock so manual visit order is unchanged. `useTripResult.refreshInPlace` keeps the detail UI mounted during successful schedule readback instead of showing a loading screen; mouse focus suppression/touch-action in the shared clock arrows reduce unwanted scroll-jumps when setting an empty time. Real device scroll behavior pending browser validation.
- **Tests:** user evidence from previous revision: optimization targeted Jest 24/24 PASS; full Jest 832/836, with 4 errors caused by missing `deleteTripDayPlacesApi` import in the TripDetailPage test, not proven backend failures; production build PASS with warnings. Fixed the missing mock import and added tests for global header, input controls, timing calculation, editable endpoint dwell, manual ordering, and in-place refresh.
- **This revision verification:** GitHub DIRECT implementation/commits only. After these UX changes, full Jest / production build / browser API and visual QA are **NOT_RUN**, so this work is not approved final V16.5 browser UX yet. No main merge, deployed changes, schema or paid routes integration.

### V16.5.1 — Approved two-phase optimizer work (2026-10-21)
- User explicitly requested: first commit the simplified optimizer UI (separate commit f384a983), **then** research/calibrate travel-time model from their fourteen Google Maps measurements and cited external studies and commit separately.
- UX-first commit: removed extra trip/day labels, made day chips horizontal-scroll, used matching unboxed SVG mode icons, removed per-segment independent time edit inputs, displayed segment departure/arrival via shared predicted timeline, replaced dense negative available-time math with a concise reservation-lateness outcome, changed user-facing dwell term to '머무르기', and added warning icon. The whole-day departure and optional end goal still control the calculation; blank end time is visually 00:00 but not applied as a constraint until modified.
- Calibration second phase: straight-line km <=1.2 chooses walking estimate, longer km chooses a single automatic urban estimate; users never select transport mode. Short route factor=1.65, base speed 5 km/h, +1 minute; long route factor=1.53, base speed 30 km/h, +7 minutes. Source evidence and observations recorded in DECISIONS; figures are provisional fallback only, not route, maps or traffic times; manual travel overrides remain authoritative.
- Frontend-only code and regression tests committed on approved feature branch; **post-change local Jest/build/real browser NOT_RUN here**. Original backend TripPlace data and paid routing services unchanged.

### V16.5.1 follow-up — booking deep link, travel hint and optimized first departure display
- Existing quick mode keeps its one-tap optimization; it uses stored place `stayDuration` or a default of 60 minutes to estimate stops. No extra quick-mode editing widget has been added pending user discussion. The visual quick path does not display detailed dwell but preview includes it.
- In careful segments, each fixed booking's unchanged booking warning now has a bold `수정하러 가기` action. It deep-links by **trip-place association ID** and trip day to `/route-result?...&edit=1&day=N&place=tripPlaceId`. The original itinerary editor opens the exact visit's schedule panel; the optimizer does not mutate source bookings directly.
- Estimated travel minutes now has a focusable/hoverable `?` hint: `실제 이동 시간과 다를 수 있으니, 직접 찾아서 넣으면 더 완벽한 계획을 짤 수 있어요`.
- Root cause of missing departure in detailed optimization: optimizer preview saves a `start` row, but TripDetailPage excluded `start` from optimized result row matching. The optimized first place now receives its computed start time while the saved/manual version remains unchanged. The fixed first place still obeys its reservation anchor, not an arbitrary overriding wish.
- Unit/UI regression tests authored, not rerun in this assistant environment. Code committed on `feat/destination-place-model`. Browser user confirmation pending.

### V16.5 follow-up — visit dwell at source and guarded optimized editing (2026-10-21)
- User-approved policy: quick sorting is one-tap with NO dwell input on the optimization page. The original itinerary inline visit editor now exposes `머무르기` (1–1440 minutes, 30/60/90/120-minute presets). It uses the existing day-scoped `PATCH .../schedule` with `stayDuration`; editing only dwell does not change fixed/arrivalTime/order. Unknown/unset dwell defaults to 60 minutes consistently with `defaultStay`. This is a frontend addition to an existing API, not a schema or backend contract migration.
- In quick setup, **only when no visits have a fixed booking**: the card shows current starting point → final destination, count of intermediate visits, and a `수정하러 가기` link to the selected day's original itinerary editor. When any fixed booking exists, keep the already approved prominent reservation warning instead.
- Applied browser-local optimized snapshots now save `mode:"quick"|"careful"` in addition to existing order/rows/warnings. When the user attempts **편집하기** from the active optimized version, show a confirmation dialog. Quick snapshots use an amber caution; careful snapshots use a strong red warning about pin/booking constraints. Old snapshots without mode get the cautious strong warning. Cancel/Escape does not enter editing; explicit `그래도 편집하기` opens the original itinerary editor. Opening an edit does not itself mutate data. Saving a changed original source can make the optimized snapshot stale under existing `sourceSignature` rules. Return to the previously selected version on finishing an edit.
- Original-trip and saved-place data are not modified by displaying warnings or by optimizer preview. No new optimize POST, persistence migration, or new routes/billing. Any editor PATCH remains explicitly user-driven.
- Jest regression tests have been authored for stay-only updates, invalid durations, time+dwell combination, quick no-booking note, stored optimizer mode, quick/careful warnings, cancel/confirm/manual editing. **Post-change frontend Jest, build, browser and real backend interaction have NOT_RUN in this assistant environment**. This UX is pending user browser approval.


### V16.5.2 — Independent manual/optimized itinerary editing (2026-10-22)
- User rejected the prior implementation where optimized edit confirmation jumped into the identical manual editor. Implemented TWO isolated editing workspaces on `/route-result`, with a source version switch also visible while editing. `&edit=1&version=optimized` opens an independent browser-local optimized editor; existing `&edit=1` opens the server-backed manual editor. Top-level and day-specific optimized edit still invoke mode-aware caution / red careful confirmation; switching from manual editing into an existing optimized draft also requires confirmation. Switching back to manual editing is immediate.
- Optimized editing loads **saved optimized order**, **computed visit times from draft rows**, **computed stay durations from draft rows** and new `stayOverrides` metadata (including the first pin's stay; values explicitly edited during optimization); memo overrides are isolated as well. Optimized editor supports revising visit time, stay, memo and moving intermediate stops using explicit up/down controls. Start/end anchors stay pinned. The UI clearly labels this separate browser-local workspace. No optimized edit calls the source TripPlace write API, and displaying or dismissing the warning does not change saved data.
- Optimized-only edits are saved through the existing account/browser-local version cache; store now preserves `stayOverrides`, `memoOverrides` and `manuallyEdited`, and is guarded by current original-source signature. Source/manual PATCH still updates the original; a subsequent original source change marks the saved optimized snapshot stale. Original view/edit is unchanged.
- The optimized editor is explicitly a **manual override of a previously computed schedule**. Adjusted arrival times, dwell and visit order are not claimed to rerun route optimization or refresh downstream ETA; the editor warns users to re-optimize and check reserved visits. Optimized version order remains the same set of trip-place association IDs; add/delete of trip places remain original-only until a separate optimized-version plan for those operations is approved.
- User-provided local targeted Jest evidence BEFORE this revision: 3/4 suites passed, 84/85 tests passed; only failure: `TripOptimizationPage.test.jsx` could not find role=group named `구간 A 예상 시간`. JSX now declares `role="group"` for the existing aria-label.
- Regression tests authored for snapshot-preserving stay/time/memo edits, manual original immutability, source staleness, pinned endpoints, edit guard and in-editor version switch. **Post-change Jest/build/browser/API NOT_RUN** in assistant environment. Do not mark browser UX final until user verifies.

### V16.5.2 regression fix — tested user build and 5 failing tests (2026-10-22)
- User ran a production frontend build after `383512a8`: **PASS with non-blocking ESLint/Browserslist warnings**. Targeted Jest: **49/54 PASS; 5 FAIL**, 3 suites total, one passed; new optimized preview model suite failed on endpoint move, four `TripDetailPage` tests failed.
- The four detail tests retained a reference to a previously mounted day-card DOM element. Rendering `DaySection` under `key={day.day + ":" + activeVersion}` remounted that card on original/optimized switches; preserving `key={day.day}` keeps the same card and its section DOM mounted while React updates the version-specific editor contents. The stable card key is intentional for the established in-place edit/switch UX.
- In optimized-only reordering, the `moveOptimizedVisit` guard blocked illegal **destinations** but not an already-pinned **source endpoint**. Explicitly reject moving the first and last elements, while permitting internal stop swaps.
- The existing user's five failing test cases already directly exercise those fixes. GitHub change committed on approved feature branch. **Post-fix targeted Jest, production build and browser QA NOT_RUN here**, awaiting the user's rerun.

### V16.6 itinerary unified UX batch (2026-10-22, feature branch; post-change test/build not run)
- User-approved immediate implementation across connected components; committed only to `feat/destination-place-model`, not main or backend/DB. Source-backed manual visit editing now drops "시작" badge, uses yellow numbered circle plus "고정" for reserved visits, shows "방문 HH:MM · 머무르기 NN분" only when at least one raw field is saved, with explicit placeholders for the other, and uses a text "수정" trigger instead of pencil.
- Optimized-only editor now uses dnd-kit sortable drag grips and the original visit row style; fixed visits marked the same way. Blue information and yellow caution notes each have dismiss X, with no automatic expiry. It supports local-only place add from destination-matched existing catalog, multi-selection delete of intermediate visits (start/end anchors pinned), and edit of optimized time, stay, memo; no write to original TripPlace. Browser-local v1 snapshot accepts original place subsets and synthetic opt:<placeId>:<nonce> extra IDs, preserves the original sourceSignature and stale checks. A "changed once" flag is set only for **actual** optimized modifications; future entry warning suppressed for that edited snapshot. Editing with no change does not suppress warning. Extra local places are not synced across browsers.
- Place-picker faint existing-check computed over ALL selected days (`selectedDays.every`), not the most recently active day.
- Day clock toggle includes adjacent animated iOS-style switch. List/button and manual/optimized segmented controls animate indicator horizontally, with reduced-motion fallback; day-card time/order/place heading alignment polished. Past trip ticket "USED" stamp and label removed; returning to schedule now uses a ticket icon instead of right arrow, entering past trip page from right animated. MySchedule and PastTrips "편집" red vs "완료" blue states.
- Itinerary detail title is now edited inline at headline font size. Blur or Enter saves, Escape cancels. Existing authenticated user's trip list is queried before rename and free numeric suffixes (1),(2),... are assigned; no success toast. Itinerary detail share button reuses existing Header ShareModal clipboard and PDF export pipeline via a detail export target, and Header back: edit -> corresponding detail -> /schedule. New PDF capture path unverified in browser; test with actual data and note PDF may differ from older RouteResult export layout.
- Careful mode features prominent truthful automatic-algorithm placement copy ("NomanGo", **not** false AI inference), and highlighted next-step guidance before segment config. Mock mode defaults OFF unless explicitly `REACT_APP_USE_MOCK=true`; frontend/.env.example defaults to false to prevent fresh local installs inadvertently using disposable mock sessions. Restart frontend after env changes.
- Added/updated Jest tests for manual fixed/summary, optimized snapshot add/delete/drag/source isolation, no-op warning retention, title collisions and auto-save, multi-day faint check, optimizer UI text, header back flow. **NO POST-CHANGE Jest, prod build, integration browser or PDF validation performed in assistant tool environment.** Must run targeted and full frontend suite and build; report actual test results separately.

### V16.7 — reported Jest regressions and home/navigation UX follow-up (2026-10-22)
- User supplied actual local evidence from previous SHA 24f21847: **production build PASS with lint/old Browserslist warnings**, selected Jest **5 suites/96 tests passed, 2 suites/10 tests failed**. The 9 TripDetailPage failures occurred because a detail page initialized in 'optimized' view incorrectly opened a nonexistent optimized edit version for a day with no saved optimized snapshot; corrected goNextStage to choose manual editor unless the **specific day** has a fresh optimized draft. Generic manual entry defaults to list mode (day-first edit still chooses its day). TripInlineEditor leftover empty DOM meta row is now conditional at element level.
- User asked to narrow desktop Chrome app view: global desktop shell CSS token `--app-width` changed from 390px to 374px (mobile remains responsive). Home horizontal rails extend to right content edge without visually empty gutter; ticket semicircular notch mask and contour removed.
- Ticket's "계속하기" was already linked to `/route-result?id=...` but the draggable rail captured pointer immediately even for taps. Fixed drag capture only after real >10px mouse movement. Home "전체 일정" now uses `/schedule` (existing Schedule wraps MySchedule), so bottom navigation highlights 일정, not 마이페이지. Existing trip planning navigates `/route-create`, Home-to-create slide-right transition explicitly enabled; Home-to-schedule already is a main tab transition.
- Ranked city photos continue linking to the existing destination route, live hot-place photos link to detail, and editorial/sample hot-place photos link to **search by verified place name** instead of synthetic fake ID, so there is a reachable appropriate page. User-visible demo data are not misrepresented as real popularity measurements.
- Search headline is now "무엇을 검색할까요?". Folder save/create confirmation notice uses a visible then fading 4.4s CSS transition and removes itself; warnings/incomplete membership warnings remain visible. Shared VisitClockStepper now explains long-pressing arrows for rapid time changes. MyPage shortcuts swapped to 저장한 장소 first (folder icon), 지난 여행 second.
- Added/updated targeted Home, folder modal, main-tab and MyPage SVG tests. No local Jest/build/browser execution possible in connected remote GitHub source editing environment; **all post-commit execution NOT_RUN** until user pulls and tests. No main/backend/DB/deployment changes; untracked local `frontend/test-failures.txt` and `frontend/test-results-latest.json` left untouched.

### V16.7 follow-up: actual place-detail bottom save toast and ranking preview link (2026-10-22)
- Found the separate **bottom-of-detail** `PlaceSavingFeedback` status line (distinct from FolderSelectModal). Success `saving.mutationStatus === "success"` now fades over 4.4 seconds and removes its element, while error / unknown result messages and retry actions remain. Added targeted Jest timer/retention test; no post-change execution.
- Home editorial/sample hot place ranking cards navigate to real name search results (not synthetic IDs) and receive "검색 결과 보기" accessible label; live hot-place ranking buttons keep "상세 보기" and real ID navigation. Responsive and pointer-gesture QA must be confirmed by user on Chrome. Previous bundle build evidence relates to the old 24f2184 SHA, not this final HEAD.

### V16.7.1 — preserve itinerary switches across edit navigation (2026-10-22)
- User reported completing V16.7 local/browser verification, then requested that **list/button view** and **manual/optimized version** remain at their last explicitly selected values across Detail -> Edit -> Done. The current turn did not include numeric Jest/build logs for that earlier validation.
- Root causes identified in actual feature-branch code: TripDetailPage forcibly chose list when entering the source editor, tabs when entering optimized edit, and reset version on edit transitions; entering bulk delete mode also forced list. More importantly, App's `RouteErrorBoundary` key originally included **all query parameters** for `/route-result`, causing the entire page to unmount when `edit/day/version` changed, discarding local switch states.
- Route boundary now keys itinerary pages by **trip ID only**, allowing same-trip editing/query navigation to retain the mounted page while a different trip ID still remounts. Explicitly chosen list/button state is preserved over async day-count refreshes and edit transitions. External booking deep links may initially choose tabs to show their target visit if no view was chosen yet.
- Version choice now changes only from a user's version-switch action (after optimized-edit warning confirmation if needed); cancelling a warning does not switch. The selected detail version is restored after editing even if the chosen day has no valid optimized snapshot and must use the original editor as previously approved. Editing in list/button view does not silently change layout; the global delete selection supports tab-by-tab, cross-day selection without forcing list mode.
- Regression tests added/updated for routed same-trip key stability, manual/optimized version preservation, warning cancellation/confirmation, list/tab day selection and cross-day delete selection. Commits on `feat/destination-place-model`; **post-change local Jest, production build, real browser and API validation NOT_RUN here**. No backend/DB, deployment or main changes.

### V16.7.2 — Persist per-trip itinerary display preferences across navigation (2026-10-22)
- User clarified V16.7.1: switch choice must persist even after leaving trip detail for the schedule list and opening it again, not merely while navigating between detail and editor. **Each trip and authenticated account gets its own browser-local last-used `list`/`tabs` and `manual`/`optimized` choice.**
- Browser `localStorage` preference module `tripDetailPreferenceStore.js` reads on entry, updates one setting only when the user changes that switch, and restores the other setting unchanged. Session-suffix normalization matches the existing per-account optimized draft scope. No server API, cookies, or DB writes. Without saved site preferences, including after clearing site storage, the defaults are **list + manual regardless of trip length or optimized drafts**. Longer itineraries no longer auto-start in tabs. A saved optimized preference without any remaining optimized snapshot safely falls back to manual.
- Entering/exiting the editor, automatic manual fallback for an unoptimized day, cancellation of optimized-edit warning, async schedule reads and bulk-delete mode do not replace a user's preferred view/version. The `/route-result` route boundary still identifies the same trip by ID. Opening a reservation deep link no longer forces tab view when the user has not chosen it.
- Successfully and explicitly applying a new optimizer plan is treated as choosing to view its optimized version and persists that choice; cancelling optimizer application leaves the prior setting unchanged. The optimized itinerary data remains in its independent local cache and never writes to the source trip.
- Added isolated preference-store tests and expanded TripDetailPage/TripOptimizationPage regressions for reentry/remount, cleared browser storage, separate trips/accounts, invalid data, missing optimized snapshots and explicit optimization apply. GitHub commits only; **post-change local Jest, build, browser and API verification NOT_RUN** at authoring. No main, backend/DB or deployment changes.

### V16.8 — User-requested home, trip date/edit, deletion and reviews follow-up (2026-10-22; source committed, execution NOT_RUN)
- **Home screenshot-driven styling:** desktop shell CSS width 374px -> 344px (user's visual preference; actual Chrome screenshot approval pending); only Home horizontal rails extend to both container edges, while continuation boarding passes use equal 16px visual gutters. Keep rectangular ticket sides, introduce a fine repeating tear-seam perforation. Carousel mouse drag release now animates over 300ms with reduced-motion fallback, avoids click on a drag, and cancels in-flight momentum on a new interaction. Actual dragging, snapping and visual alignment are pending browser QA.
- **Trip date edit:** an inline pencil next to detail's date range opens animated calendar modal showing original start/end and month/year controls. A valid changed range offers a floating `날짜 수정` dock above the fixed nav; outside click, X or Escape dismiss with motion. Backend write uses existing owned-trip PUT with a fresh trip/readback verification, preserves other fields/nullable coordinates, rejects concurrent trip metadata changes and rejects shortening when visits would fall outside the new day count. No DB schema change. Real API behavior, ambiguities and date-change effects on optimized plans still need live verification; no automatic retries after uncertain network outcomes should be added.
- **Optimized editor parity:** day title has the optimization method badge (`빠른 정렬` for quick, `최적화` otherwise), and header +/trash mirror the original editor's controls. + opens the shared destination/folders place-picker UI with `version=optimized`, which writes **only to browser-local optimized draft** and never uses the source TripPlace POST. Trash selects only removable intermediate optimized stops and presents the same fixed-position selection dock as original; no source delete API calls. Stale/missing optimized drafts disable add/delete. Client catalog/readback tests added; local/browser NOT_RUN.
- **Trip deletion:** suppress unrequested success count text from shared upcoming/past deletion flow, preserve actionable errors. Upcoming schedule cancels in-flight fetches on confirmed deletion and avoids immediate window-focus list refresh while edit/deletion is in progress to mitigate user-reported flicker. A one-off deletion failure later succeeded according to user but lacks failing HTTP/log/ID data, so root cause NOT_CONFIRMED.
- **Reviews:** backend now checks whether a user already reviewed the same place before plain/photo insert and returns 409; frontend shows an edit-existing guidance message for 409. Public ReviewResponseDto now includes the writer's nickname from User; Detail already prefers the nickname field. This application-level duplicate check can race between concurrent requests; enforcing a database unique constraint needs data audit and an approved safe migration. Author's email still exists in legacy response for compatibility. No review production data was modified.
- **Cross-device optimized sync is NOT IMPLEMENTED.** Original trips and TripPlaces remain server-backed, but optimized drafts and optimized-only additions/memos/times/orders still rely on account-scoped browser localStorage. To meet requested cross-device parity, implement an owner-authorized server optimized-version API and durable schema with source-signature/staleness/concurrent edit policy, safe migration of existing browser snapshots, and appropriate data backup/rollout. Preserve per-device layout/manual-vs-optimized display preferences in existing browser localStorage. Do not report current local drafts as device-synced or overwrite original trip data.
- **Verification:** Code changes and targeted tests committed to `feat/destination-place-model` via GitHub DIRECT. Frontend Jest, backend Gradle/JUnit, production frontend build, API/DB readback, and real Chrome tests for this batch have NOT_RUN in connected GitHub editing environment. No `main`, deployment, database migration, or destructive user data operations.

### V16.8.1 — independent optimized itineraries, scrolling and return-path bug fixes (2026-10-22)
- User local evidence before this batch: **4/4 frontend suites, 79/79 tests passed; production build succeeded with ESLint/Browserslist warnings** at `0940573`. Backend ReviewServiceTest also succeeded before this batch (3 deprecation warnings). This does not validate V16.8.1 changes.
- **Independent optimized drafts:** An optimized snapshot is no longer invalidated or editing-blocked when the manual TripPlaces change. The browser store records source-place snapshots for new drafts, preserves old draft data and source fingerprint on subsequent optimized edits, and allows legacy drafts without the original places to be read; missing legacy place metadata is represented conservatively from saved rows. A changed source now raises an informational recalculation warning rather than hiding or locking the optimized itinerary. The manual itinerary is never overwritten. Saved optimized days without a source day can still be opened and edited if their dates remain in the trip.
- **Version preservation:** Both `편집하기` and per-day edit keep the selected optimized workspace even if the chosen day has no optimized draft; the optimized editor correctly presents its empty day state rather than silently switching to manual. This supersedes V16.7's old fallback-to-manual-on-empty-day rule. Continue preserving browser-local per-trip version/layout preferences independently.
- **Optimized picker:** The global Back button now preserves `version=optimized`, target day and past-trip origin. Day buttons are selectable in optimized mode (including multiple days). Existing optimized versions for ALL requested days are validated before the write; `saveOptimizedDays` commits the selected optimized drafts with one `localStorage.setItem` (no source TripPlace POST). Days without a saved optimized version require optimizing that day first. Removed intermediate-place deletion guidance, retained controls and floating delete dock. Day method label now uses yellow for quick sort and purple for careful optimization.
- **Responsive editor:** edit-mode canvas fills the visible app viewport height and shell width regardless of viewport resize, without applying blue card backgrounds.
- **Home rails:** city/hot rails keep proper gutter before the first and after the last photo, while the padding scrolls out of view between photos; a damped (365–590ms) release transitions to a card's exact snap coordinate, preventing a second abrupt CSS-snap jump. Native touch scrolling, reduced-motion, click-vs-drag semantics and scroll thumb remain.
- **Owned review place photo:** backend `/api/mypage/reviews` adds place latitude/longitude/address to its response and frontend passes that geography/ID/region/name into the verified place-image resolver. The card's lead image no longer incorrectly uses the first uploaded review attachment as a place thumbnail; attachment strip stays separate. Unknown place photography still uses a neutral fallback rather than a fabricated image.
- **Past trips:** PastTrips marks entry to TripDetail with `origin=past`; detail↔edit transitions retain that origin and global Header Back returns to `/mypage/past-trips` after exiting edit, instead of `/schedule`. Ordinary schedules keep the original back behavior.
- Regression tests: independent draft under changed/manual-removed source, atomic multi-day optimized additions, selected optimized editor, missing-day behavior, Header Back, past-trip origin, review place thumbnail, and revised home gutter checks. **Post-change Jest/build/JUnit/browser not run here; QA required.** No main branch/DB schema/deployment/data deletion or backend optimization sync.

### V16.8.2 — shared scrollbar spring and precise boarding-pass punch-out (2026-10-22)
- User confirmed backend `MyReviewQueryServiceTest` succeeds, and reported other browser functionality looks acceptable. Supplied frontend log at `937532a`: **6/7 suites passing, 99/100 tests passing, production build successful with warnings**. The single failing old expectation incorrectly required the manually made version on an optimized trip's unoptimized day; V16.8.1 explicitly changed that policy to remain on the optimized workspace. Updated this obsolete assertion rather than changing approved behavior.
- Home carousel range scrollbar now springs too: on pointer drag the visible cards ease behind the actively positioned thumb (rAF follow, snap disabled), and on release settle to the exact card snap point using the **same damped release** as dragging the cards. Keyboard/track changes use the same settle path. New pointer interaction cancels prior momentum; auto-scroll pauses; reduced-motion uses immediate alignment. Chrome visual QA still needed for touch, pointer and looped hot-place rail behavior.
- Continuation boarding passes restore **true semicircular cutouts** at the two edges via the existing composite radial silhouette mask and edge outline. A zero-height perforation overlay sits precisely at the boundary between flex-height pale blue ticket body and fixed 48px white footer; `--home-notch-center:calc(100% - 49px)` accounts for the outer 1px border. No cutout/pseudo elements affect the card's flex sizing or click target. Preserve symmetrical horizontal card gutters and the distinct first/last ranking-photo spaces.
- Home carousel and ticket styling regression tests were updated for new async scrollbar motion and actual aligned semicircle geometry; frontend TripDetailPage stale test expectation fixed. Changes committed only on `feat/destination-place-model`. **All post-change Jest/build/browser tests remain NOT_RUN in this GitHub DIRECT session**. No backend, DB, main, deploy, optimized sync changes.

### V16.8.2 — user local automated verification (2026-10-22)
- User fast-forwarded local `feat/destination-place-model` from `937532a` to **`431a09c`** while preserving two pre-existing untracked test logs. No tracked local modifications were reported.
- At `431a09c`, user ran `npm test -- --watchAll=false --runInBand --runTestsByPath src/Homepage/Home.test.jsx src/RouteResult/TripDetailPage.test.jsx`: **2/2 test suites PASS, 56/56 tests PASS**, no snapshot failures.
- At the same local HEAD, user ran `npm run build`: **production frontend build SUCCESS with warnings** (ESLint hooks/unused variables, old Browserslist data, and Node `fs.F_OK` deprecation). These warnings did not fail the build; no blanket lint cleanup was requested.
- User also supplied an earlier **`MyReviewQueryServiceTest` backend BUILD SUCCESSFUL** log (6s), relevant to prior review-photo work, not changed by V16.8.2. Earlier frontend logs at `937532a` showed 99/100, superseded by the focused 56/56 passing validation at `431a09c` for the previously failing TripDetailPage and Home suites. **The full frontend suite at `431a09c` was NOT_RUN** based on user evidence.
- **Still NOT_VERIFIED by Chrome feedback at this commit:** real scrollbar spring feel (mouse and keyboard, loop wrap, mobile touch), ticket half-cutouts matching the actual two-tone seam at various screen sizes. No production deployment or API/DB tests were part of this verification.

### DATA_600_DESCRIPTIONS (2026-10-22)
- 최신 장소 기준은 `backend/src/main/resources/data/places_insert.sql`의 **600개 장소**다. 기존 EC2 운영 백업의 375개 장소는 배포 이전 레거시 상태이며 최신 장소 수의 기준이 아니다.
- 사용자 제공 `장소 소개글 최종 수정.xlsx`의 600개 기존/신규 설명을 최신 seed 600행의 지역·이름·주소·좌표·카테고리·기존 설명과 1:1 전수 대조했고 불일치 0건을 확인했다.
- 최신 seed 600행에서 **description 문자열만** 사용자 신규 소개글로 교체했다. 장소 추가/삭제, ID 재배치, 카테고리 변경, DB 적용은 포함하지 않는다.
- 현재 사용자 로컬 375개 복원/마이그레이션 실험 DB는 600개 장소 적용 검증의 기준으로 사용하지 않는다. 600개 로컬 DB 업데이트 및 운영 DB 600개 전환은 별도 검증/승인 작업이다. 기존 사용자·여행·저장 장소 FK를 보존하지 않는 운영 테이블 교체는 금지한다.
- 코드 반영은 로컬 DB/운영 DB의 데이터 변경이나 운영 배포를 의미하지 않는다. Excel 소개글의 외부 사실 검증은 별도 작업이다.


- 2026-11-09 후속 추가: 도쿄 팀랩 플래닛 도쿄, 갓파바시 도구거리, 고이시카와 고라쿠엔 사진 3개를 Commons 원본 설명·저작자·라이선스 기준으로 추가. 팀랩/갓파바시는 촬영 GPS와 SQL 좌표가 각각 약 0.13km/0.05km 차이. 고이시카와는 파일명·Commons 카테고리로 장소 확인(촬영 GPS 정보 없음). 신규 키 `verified-164`~`verified-166`; 사용자 시각 검토는 아직 대기.


### 2026-11-09 — 장소 사진 보완 2차 묶음 (20개)

- `reviewBatch: 2026-11-09-batch-02`로 20개를 별도 식별해 신규 검토 갤러리에서 이전 70개와 분리한다.
- 도쿄 8개, 마닐라 3개, 서울 4개, 부산 2개, 방콕 3개를 추가했다.
- 각 항목은 Commons 파일 설명/카테고리·저작자·라이선스를 확인했다. 카메라 GPS가 있는 9개 사진은 SQL 좌표와의 거리를 확인했고 모두 250m 이내다. GPS가 없는 항목은 Commons의 파일 설명/장소 카테고리로 확인했으며 검토 메모에 근거를 남겼다.
- 주의: 도쿄 캐릭터 스트리트 사진은 파일 설명이 비어 있지만 Commons 장소 카테고리와 2024년 촬영 GPS가 확인된다. 서울약령시한의약박물관 사진은 YouTube CC BY 3.0 영상의 스틸 이미지다. 마닐라 오션 파크 사진은 2010년 자료다. 마하나콘 사진은 스카이워크 내부가 아니라 타워 외관 사진이다. 사용자 시각 검토 대상이다.
- 2차 매핑 반영 후 정적 소스 기준 423/600개, 미매핑 177개. 운영 DB/API/브라우저 전체 검증은 아님.

### 2026-11-09 — 장소 사진 보완 3차 묶음 (홍콩 5개)

- `reviewBatch: 2026-11-09-batch-03`으로 웨스트 카오룽 아트 파크, 제이드 마켓, 캣 스트리트, IFC 몰, 애버딘 프롬나드 5개를 추가했다.
- 제이드 마켓은 현재 이전된 새 상하이 스트리트 사진 대신 SQL의 Kansu Street / Battery Street 주소와 직접 일치하는 2010년 시장 입구 사진을 사용했다.
- 각 사진은 Wikimedia Commons 파일 설명·장소 카테고리·저작자·재사용 라이선스를 확인했고, IFC 몰은 카메라 GPS가 SQL 좌표에서 약 0.09km 이내임을 확인했다. 나머지는 장소명이 명시된 파일/카테고리를 기준으로 식별했다.
- 반영 후 정적 소스 기준 428/600개 매핑, 미매핑 172개. 로컬 Jest·빌드·브라우저 시각 검증은 사용자 확인 전이므로 완료로 처리하지 않는다.
- 운영 프론트 배포 저장소, Netlify, EC2, 운영 DB는 변경하지 않았다.



### 2026-11-09 — 2차 20개 이미지 URL 검증 실패로 격리

- 2차 묶음 20개는 Commons 원본 파일 페이지와 이미지 URL을 동일한 것으로 취급한 잘못된 수동 썸네일 경로가 포함되어 로컬 HTML에서 이미지 로딩에 실패했다.
- 해당 20개 항목을 `placeImages.json`과 `credits.html`에서 제거했다. 유효한 사진으로 집계하지 않으며 1차 70개 매핑은 유지한다.
- 이후 batch-04에서 사용자 검토 통과 17개를 올바른 Commons 경로로 복구하고, 사용자 지적 8개를 재선정(그중 3개는 격리되어 있던 미매핑을 재추가), 신규 3개를 추가했다. 최신 정적 소스 기준 431/600개 매핑, 169개 미매핑이다.

### 2026-11-09 — 사진 재매핑 + 신규 20개 batch-04

- 사용자 지적 8개(망원시장, 수그보 메르카도, 도쿄 라멘 스트리트, 스모 박물관, 마닐라 오션 파크, 제이드 마켓, 캣 스트리트, IFC 몰)를 장소성이 더 직접적으로 보이는 사진으로 교체/재추가했다.
- 망원시장은 Commons의 기존 1개 사진을 반복하지 않고 서울특별시 공식 'Inside view of Mangwon Market' 사진으로 변경했다. 공식 페이지가 무상 editorial/commercial reuse를 명시하며, 외부 이미지 허용은 mediahub.seoul.go.kr의 정해진 이미지 경로만 허용하도록 좁게 추가했다.
- 이전에 격리된 20개 중 사용자 검토에서 문제 지적이 없던 17개를 정확한 Wikimedia thumbnail 경로로 복구했다. 여기에 타임스퀘어 영등포, 롯데월드몰, 라마 섬 3개를 새로 추가해 '신규 20개'를 구성했다.
- 지적 8개 중 도쿄 라멘 스트리트는 밝은 주간 통로 사진, 스모 박물관은 기존 전시물 사진과 다른 Sumo Museum 지정 이미지, 마닐라 오션 파크는 남문 Welcome Arch 외관 사진으로 재선정했다.
- `reviewBatch: 2026-11-09-batch-04`에는 교체 8개 + 신규 20개, 총 28개가 들어간다. 총 매핑은 431/600, 미매핑 169개.
- GitHub 코드/출처/회귀 테스트는 반영하지만, 사용자 로컬 Jest·빌드·실제 앱 브라우저 검증은 별도이며 완료로 주장하지 않는다. 운영 Netlify/EC2/DB는 미변경.

### 2026-11-09 — 장소 사진 보완 batch-05 (신규 40개)

- 사용자 요청에 따라 신규 매핑 단위를 20개에서 **40개**로 확대했다. `reviewBatch: 2026-11-09-batch-05`에는 신규 40개만 들어간다.
- 이번 배치는 도쿄 3, 마닐라 2, 서울 9, 경주 1, 제주 5, 부산 2, 방콕 1, 로스앤젤레스 2, 홍콩 5, 치앙마이 3, 푸꾸옥 3, 다낭 4개다.
- 수동으로 Wikimedia thumbnail 해시 경로를 조합하지 않고 `https://commons.wikimedia.org/wiki/Special:Redirect/file/...?...width=960`을 기본 이미지 URL로 사용한다. resolver와 검토 HTML 생성기는 정확한 Commons 호스트·파일 리디렉션 경로·폭만 허용하도록 보수적으로 확장했다.
- 문래창작촌, 스타피쉬 비치, 제주신라호텔처럼 이전 조사에서 피사체/시설 오인 가능성이 확인된 항목은 이번 배치에 넣지 않았다. SQL 장소명·주소·좌표는 변경하지 않았다.
- batch-05 반영 후 정적 소스 기준 **471/600개 매핑, 미매핑 129개**. identityKey/credit 중복이 없어야 하며, 사용자 시각 검토 전에는 사진 품질 승인을 완료로 간주하지 않는다.
- 로컬 Jest·빌드·실제 앱 브라우저 검증은 사용자 pull 전이므로 NOT_RUN. 운영 프론트 배포 저장소, Netlify, EC2, 운영 DB는 변경하지 않았다.

### 2026-11-09 — 장소 사진 보완 batch-06 (서촌 교체 1 + 신규 40)

- 사용자 검토에서 batch-05 중 **서촌마을**만 교체 요청. 기존 사진 대신 2024년 누하동 서촌마을 공식 관광사진 `Seochon Village, Nuha-dong.jpg`로 변경했고 credit `verified-629`는 유지했다.
- 신규 40개를 추가해 `reviewBatch: 2026-11-09-batch-06` 검토 대상은 총 **41개**다.
- batch-06 반영 후 정적 소스 기준 **511/600개 매핑, 미매핑 89개**. identityKey/credit 중복 없음.
- 로컬 Jest·빌드·실제 앱 브라우저 검증은 NOT_RUN. 운영 Netlify/EC2/DB는 변경하지 않았다.



## 2026-11-09 — 장소 사진 보완 추가 진행 (batch 11)

- 최신 원격 기준 커밋 `bc52baa6e488f8d1a0be3e9fbc5d708c1d74349e`에서 `placeImages.json` 528개 매핑을 확인했다. SQL 파일 주석 기준 전체 대상은 600개이며, 이번 batch 11에서 9.81파크 제주 1개를 추가해 현재 매핑은 529개, 미매핑은 71개다.
- 신규 사진은 Wikimedia Commons의 `9.81파크 제주 부스터스테이션 전경.jpg`로, 파일의 한국어 설명이 해당 시설을 직접 식별하고 CC BY-SA 4.0 재사용 조건 및 저작자를 확인했다. 사진은 공원 외부가 아닌 부스터스테이션 실내 사진이므로 카드 대표 이미지로서의 시각적 적합성은 사용자 최종 갤러리 검토 대기.
- `placeImages.json` 및 `frontend/public/place-images/credits.html`에 함께 등록했다. `placeId=null`로 두어 SQL의 미확인 PK를 추정하지 않는다. 신규 검토 배치 키는 `2026-11-09-batch-11`.
- 이 커밋은 매핑과 출처 기록만 반영한다. Jest, 전체 빌드, 실제 브라우저 로딩, 71개 잔여 장소 재조사 및 최종 신규 사진 갤러리는 아직 미실행/진행 중이다. 운영 배포, 프론트 별도 배포 저장소, EC2 및 DB는 변경하지 않았다.



## 2026-11-09 — 장소 사진 보완 추가 진행 (batch 12)

- 기존에 정확히 확인되어 있던 마닐라 Star City 사진이 SQL의 `스타 디스트릭트 (파사이)`와 이름 불일치로 매칭되지 않던 문제를 발견했다. 기존 사진은 Pasay CCP Complex의 Star City 놀이공원 야간 전경이며, SQL 주소/좌표가 같은 시설을 가리키는 점을 확인해 `aliases`에 SQL 명칭을 추가했다. 새 사진 중복 등록 없이 기존 CC0 1.0 사진을 재사용한다.
- 신규 사진 검토 HTML 생성기를 특정 batch-06에 한정하지 않고 `verifiedOn === '2026-11-09'`인 신규/교체 사진 전체를 포함하도록 수정했다. 기존 2026-10-14 사진 333개는 계속 제외한다.
- placeImages 항목 수는 529개 유지(별칭으로 SQL 1곳 추가 연결). 정적 이름/별칭 매칭 시 잔여 미매핑은 기존 71개에서 70개로 감소한다. SQL 파서가 598행만 인식했으므로 최종 600개 정확한 전수 집계는 별도 검증이 필요하다.
- Jest, 빌드, 외부 이미지 HTTP/브라우저 로딩은 NOT_RUN. 운영/배포 저장소·EC2·DB 미변경.



## 2026-11-09 — 장소 사진 보완 추가 진행 (batch 13)

- 푸꾸옥 `스타피쉬 비치`: Wikimedia Commons의 `Starfishes on the Starfish Beach, Phu Quoc, Vietnam.jpg`를 추가했다. 파일 캡션/설명과 저작자 Alexey Komarov, CC BY-SA 4.0을 확인했다. 단, 내장 촬영 GPS가 SQL 좌표와 약 6km 차이 나므로 좌표 불일치를 노트에 명시하고 DB 값은 변경하지 않았다.
- 푸꾸옥 `촌촌 카페`: Wikimedia Commons의 `Chuon Chuon Bistro & Bar, Phu Quoc.jpg`를 추가했다. 파일의 영문·베트남어 캡션이 장소를 직접 명시하고 저작자 Tuong Lam Photos, CC BY-SA 4.0을 확인했다.
- `placeImages.json` 및 `credits.html` 동시 갱신. 신규 사진은 batch 13이며 전체 신규 사진 갤러리 생성기 필터에 포함된다.
- 총 매핑 531개. SQL 이름/별칭 기반의 남은 매핑은 최신 SQL을 다시 파싱해 검증해야 한다. Jest/빌드/실제 브라우저 로딩은 NOT_RUN. 운영/배포 저장소·EC2·DB 미변경.



## 2026-11-09 — 장소 사진 보완 추가 진행 (batch 14)

- 오사카 `칸데오 호텔 오사카 난바`의 실제 외관 사진 `Candeo Hotels Osaka Namba.JPG`를 Wikimedia Commons에서 확인해 추가했다. 파일 설명은 영문/일문으로 해당 호텔을 직접 명시하고, 저작자 Abasaa가 Public domain으로 공개했으며 원본 크기는 1920×2560이다.
- `placeImages.json`과 `frontend/public/place-images/credits.html`에 같은 출처/저작권 정보를 등록했다. 신규 검토 batch는 `2026-11-09-batch-14`.
- 매핑 항목 수는 532개. SQL 600개 중 68개가 남아 있으며, 이 수는 다음 검증에서 이름/별칭 기준으로 재산정한다. Jest/빌드/이미지 HTTP 및 브라우저 로딩은 NOT_RUN. 운영/배포 저장소·EC2·DB 미변경.



## 2026-11-09 — 장소 사진 보완 추가 진행 (batch 15)

- 부산 `서면 돼지국밥골목`에 Wikimedia Commons의 `Seomyeon.jpg`를 추가했다. 파일 설명은 부산 서면 거리라고 명시하고, 카메라 GPS 35.156083,129.060775는 SQL 좌표와 약 130m 차이다. 저작자 Christophe95, CC BY-SA 4.0.
- 사진은 서면 상권의 야간 거리 전경이며 특정 국밥집 간판이나 골목 입구가 보이는 사진은 아니므로 최종 갤러리에서 대표사진 적합성을 확인한다. 출처/라이선스 표기를 credits에 추가했다.
- 매핑 533개. SQL 전수 이름/별칭 잔여 수는 별도 재계산 필요. Jest/빌드/실제 HTTP/브라우저 검증 NOT_RUN. 운영/배포 저장소·EC2·DB 미변경.



## 2026-11-09 — 장소 사진 보완 추가 진행 (batch 16)

- 세부 `힐루뚱안 해양보호구역`에 Wikimedia Commons의 `Nalusuan dive trip May 2025 004.jpg`를 추가했다. 파일 저작자는 Martin Michlmayr, CC BY-SA 4.0이며 카메라 GPS는 10.205664,123.983900이다. Hilutungan Island 가이드의 사진 설명은 해당 보트가 sanctuary 인근 정박 지점에 있다고 식별한다. SQL 좌표와 거리는 약 0.65km.
- 사진은 보호구역 수중 산호초가 아니라 인근 보트 정박 장면이므로 검토 노트에 대표 이미지 적합성 제한을 명시했다. `credits.html` 출처/라이선스도 함께 갱신했다.
- 현재 매핑 항목 535개. 최신 600 SQL 기준 잔여는 다음 전수 재대조에서 확인한다. Jest/빌드/HTTP/브라우저 검증 NOT_RUN. 운영/배포 저장소·EC2·DB 미변경.



## 2026-11-09 — 장소 사진 보완 추가 진행 (batch 17)

- 오사카 `팀랩 보타니컬 가든`에 Wikimedia Commons의 `View of the pond in Nagai Park, January 2024 - 9782.jpg`를 추가했다. 사진은 teamLab Botanical Garden Osaka의 실제 개최 장소인 나가이 식물원 내부 연못을 보여주며 촬영 GPS 34.614040,135.524663, 소구역 메타데이터 `大阪市立長居植物園`, 저작자 Laitche, CC BY-SA 4.0을 확인했다.
- 전시 작품 조명 사진은 아니고 개최 장소인 식물원 자체의 사진이므로, 검토 노트에 전시 콘텐츠와의 차이를 명시했다. 출처/라이선스 표기를 credits에 함께 등록했다.
- 매핑 535개. 600 SQL 이름/별칭 기준 미연결 수는 다음 전수 집계에서 확인한다. Jest/빌드/HTTP/브라우저 검증 NOT_RUN. 운영/배포 저장소·EC2·DB 미변경.



## 2026-11-09 — 장소 사진 보완 추가 진행 (batch 18)

- 세부 `날루수안섬`에 Tourist Booklet의 해당 섬 전용 대표 사진을 추가했다. 페이지의 이미지 대체 설명은 날루수안섬의 오버워터 숙소와 스노클러를 명시하고, 이미지 크레딧은 Benedictus / Pixabay, Pixabay Content License로 표시되어 있다. 원본 호스팅 URL과 페이지 출처 및 라이선스 요약을 credits에 기록했다.
- 장소 페이지는 날루수안섬을 Gilutongan, Cordova, Cebu의 리조트 섬 및 해양보호구역으로 설명한다. 사진은 섬 시설과 해역을 직접 보여주는 대표 이미지이며 시각 검토는 갤러리에서 진행한다.
- 매핑 536개. 최신 SQL 이름/별칭 기준 잔여는 다음 전수 대조에서 재계산한다. Jest/빌드/실제 HTTP/브라우저 검증 NOT_RUN. 운영/배포 저장소·EC2·DB 미변경.



## 2026-11-09 — 장소 사진 보완 추가 진행 (batch 19)

- 서울 `서울달`에 서울관광재단 Seoul Tourism Archive의 공식 사진 `SEOULDAL`을 추가했다. 아카이브 ID `ARP00fku1`, 2304×3072, Yeouido/Yeongdeungpo 태그, KOGL Type 1을 확인했다. 이미지에는 여의도 야간의 서울달 기구가 직접 보인다.
- 저작자 개별 표기는 아카이브 상세 페이지에 없어 기관명 Seoul Tourism Organization을 출처/표시자로 기록했다. 서울관광재단 저작권 정책상 KOGL Type 1은 출처 표시 조건으로 상업·비상업 이용 및 변경이 가능하다. 원본 URL, 아카이브 기록 및 라이선스 링크를 credits에 추가했다.
- 매핑 537개. SQL 600개 이름/별칭 기준 미연결 수는 전수 재계산 필요. Jest/빌드/HTTP/브라우저 검증 NOT_RUN. 운영/배포 저장소·EC2·DB 미변경.



## 2026-11-09 — 장소 사진 보완 추가 진행 (batch 20)

- 경주 `경주 보문정`: Korea Tourism Organization open-data의 보문정 공식 사진을 연결했다. KTO 장소 데이터 주소는 신평동 150-1이며, KTO open-data attribution record가 이 장소의 5개 사진을 KOGL Type 3으로 명시한다. 원본 CDN `tong.visitkorea.or.kr/cms/resource/10/2654210_image2_1.jpg`, 출처 KTO, Type 3 링크를 기록했다.
- 제주 `노형슈퍼마캩`: KTO open-data의 노형슈퍼마캩(89 Nohyeong-ro) 공식 사진을 연결했다. 해당 장소의 9개 사진이 KOGL Type 3으로 명시되어 있고 KTO CDN 원본 `tong.visitkorea.or.kr/cms/resource/82/3350682_image2_1.jpg`를 사용한다.
- KOGL Type 3은 상업적 이용은 허용하지만 원본 변경은 금지하므로 사진 원본을 편집하지 않고 비율을 유지해 표시해야 한다. 출처는 Korea Tourism Organization으로 credits에 기록했다.
- 매핑 540개. SQL 전수 이름/별칭 기준 남은 수는 다음 집계에서 재계산. Jest/빌드/실제 브라우저 로딩 NOT_RUN. 운영/배포 저장소·EC2·DB 미변경.



## 2026-11-09 — 장소 사진 보완 추가 진행 (batch 21)

- 경주 `경주 풍력발전단지`에 경주시 공식 관광자원 이미지 포털의 `풍력발전소의 운해` 사진을 추가했다. 이미지 상세 항목 5242는 촬영자 최일원, 원본 크기 5616×3744, 경주시 관광자원 이미지 저작권/출처표시를 명시한다. 썸네일은 경주시 서버에서 직접 로드한다.
- 사용 조건은 표준 CC 라이선스가 아니다. 경주시 포털은 사진을 무료 공개하지만 출처 표시를 요구하고 개인·공익적·교육적 사용을 허용하며 제3자 양도/제공을 금지한다. NomanGo 졸업프로젝트의 비상업적 교육 시연 용도로만 제한해 원격 표시하고, 사진 파일을 재배포·변형하거나 상업적으로 사용하지 않는다. 사용 범위가 바뀌면 경주시에 별도 허가를 받아야 한다.
- 사진 상세에 촬영 장소 좌표는 없으므로 경주 관광 안내가 설명하는 경주 풍력발전 바람의 언덕 사진으로 분류하되 위치 메타데이터 검증 제한을 기록했다.
- 매핑 540개. SQL 이름/별칭 기준 남은 수는 다음 정적 집계에서 확인한다. Jest/빌드/HTTP/브라우저 검증 NOT_RUN. 운영/배포 저장소·EC2·DB 미변경.



## 2026-11-09 — 장소 사진 보완 추가 진행 (batch 22)

- 제주 `산방산 탄산온천`에 Korea Tourism Organization TourAPI의 실제 시설 사진을 추가했다. ClubKorea 기록은 장소명과 주소(192 Sagyebuk-ro 41beon-gil, Andeok-myeon, Seogwipo-si, Jeju-do), 사진 출처 Korea Tourism Organization, KOGL Type 3을 명시하고 KTO CDN 원본 `/cms/resource/24/3569424_image2_1.jpg`로 연결한다. VISITKOREA 공식 장소 정보도 동일 주소를 확인한다.
- KOGL Type 3이므로 원본 이미지는 크롭·편집·변환하지 않고 비율을 유지해 표시한다. credits에 출처와 라이선스를 함께 기록했다.
- 매핑 541개. 전체 SQL 이름/별칭 기준 미연결은 다음 전수 재계산에서 확인한다. Jest/빌드/HTTP/브라우저 검증 NOT_RUN. 운영/배포 저장소·EC2·DB 미변경.



## 2026-11-09 — 장소 사진 보완 추가 진행 (batch 23)

- 푸꾸옥 `선셋 사나토 비치 클럽`에 ccnull.de 사진 ID 1016344를 추가했다. 사진 제목/키워드가 Sunset Sanato Beach Club을 직접 명시하고, 촬영자 Marco Verch, CC BY 2.0, 6000×4000 원본, 촬영일 2020-12-22를 기록한다. 카약·패들과 선베드/파라솔이 있는 실제 해변 사진이다.
- ccnull.de가 제공하는 필수 표시 형식에 맞춰 저작자 Marco Verch 및 ccnull.de 출처 링크를 기록하고, 원본 라이선스 CC BY 2.0 링크를 함께 등록했다.
- 매핑 542개. SQL 600개 이름/별칭 기준 미연결은 다음 전수 재계산에서 확인한다. Jest/빌드/HTTP/브라우저 검증 NOT_RUN. 운영/배포 저장소·EC2·DB 미변경.



## 2026-11-09 — 장소 사진 보완 추가 진행 (batch 24)

- 경주 `힐튼 경주`에 Wikimedia Commons의 `Gyeongju Hilton 경주힐튼호텔 (5281871885).jpg`를 추가했다. Commons 설명이 보문호 인근 Hilton 호텔임을 명시하고, 촬영 GPS 35.840986,129.284963은 SQL 좌표와 약 0.33km 차이다. 저작자 InSapphoWeTrust, 원본 Flickr 파일, CC BY-SA 2.0을 확인했다.
- 사진 출처와 저작자, CC BY-SA 2.0 라이선스를 credits에 기록했다.
- 매핑 544개. SQL 600개 이름/별칭 기준 남은 수는 다음 전수 재계산에서 확인한다. Jest/빌드/HTTP/브라우저 검증 NOT_RUN. 운영/배포 저장소·EC2·DB 미변경.



## 2026-11-09 — 장소 사진 보완 추가 진행 (batch 25)

- 부산 `동래파전 골목`에 KTO TourAPI가 제공하는 `동래할매파전` 실제 매장 사진을 추가했다. OnTrip 장소 페이지는 정확한 주소 `부산 동래구 명륜로94번길 43-10`과 한국관광공사 CDN 이미지들을 제공한다. 이 점포는 동래파전 골목의 대표 음식점이므로, 골목 전체 전경이 아닌 대표 점포 사진임을 reviewNote에 명시했다.
- ClarioSync의 동일 점포 이미지 출처 표시는 KTO 사진에 KOGL Type 1 및 Type 3가 혼재하지만 개별 파일별 유형은 표시하지 않는다. 따라서 이 사진은 개별 유형이 확인되기 전까지 더 엄격한 비상업 이용·원본 변경 금지 조건으로만 제한하고, 출처를 Korea Tourism Organization으로 표시했다. 상업 이용/편집 전에 개별 유형 확인 필요.
- 매핑 544개. SQL 이름/별칭 기준 남은 수는 다음 전수 재계산에서 확인한다. Jest/빌드/실제 HTTP/브라우저 검증 NOT_RUN. 운영/배포 저장소·EC2·DB 미변경.



## 2026-11-09 — 장소 사진 보완 추가 진행 (batch 26)

- 치앙마이 `리스트레토 커피`에 Wikimedia Commons의 `Latte art cappuccino.jpg`를 추가했다. 파일 설명은 Doppio Ristretto coffee shop in Chiang Mai에서 촬영된 라테 아트라고 명시하며, 카메라 GPS 18.799087,98.967175는 SQL 좌표와 약 0.21km 차이다. 저작자 Takeaway, CC BY-SA 3.0, 원본 1916×1920.
- 출처/저작자/라이선스 정보를 credits에 추가했다.
- 매핑 545개. SQL 이름/별칭 기준 미연결 수는 다음 집계에서 확인한다. Jest/빌드/HTTP/브라우저 검증 NOT_RUN. 운영/배포 저장소·EC2·DB 미변경.

## 2026-11-14 — 남은 사진 49개 로컬 반영 및 전달

- 기준: Reormo/nomango_fullstack, feat/destination-place-model, 58dd4fedaf6a69e245265f1930341954500383f1.
- 원격 원본 매핑 551개에 새 로컬 사진 49개를 추가하여 전달본 placeImages.json은 600개.
- 이전 검토 HTML에서 42개 사진을 복구하고 7개 사진을 추가 확보. 새 49개 사진 파일과 credits를 함께 제공.
- 리스트레토 커피 매핑 주소의 철자 오류를 SQL 주소와 일치시킴. 스타 시티의 잘못된 스타 디스트릭트 별칭 제거.
- 기존 출처 11개 URL을 거절하던 처리를 번들 매핑의 정확한 HTTPS URL만 허용하도록 수정.
- PlacePhoto가 preserveFullImage를 반영하도록 수정하고, 사진이 없는 경우 null 재시도 상태 참조 오류를 수정.
- 49개 중 시설명 기반 사진 39개, 일반 체험 대표 사진 8개, 지역 참고 사진 2개. 스타 디스트릭트는 장소명 미확인 상태로 파사이 로하스대로 주변 참고 사진을 명시.
- 새 6개 사진의 재사용 허가는 미확인. 이전 42개의 권리 정보는 복구한 기록이며 이번 작업에서 전부 재검증한 것으로 보지 않음. 기존 비상업 조건 17개를 보존.
- 주소/좌표 차이, 오래된 시설 사진, 체험 운영사 미지정은 각 reviewNote에 명시. SQL/API의 장소·좌표는 변경하지 않음.
- PASS: 실제 Jest 37개(매핑 31, PlacePhoto 6); 최신 SQL을 직접 파싱한 600곳 모두 각기 다른 사진 레코드와 연결, 빈 URL 0개.
- PASS: 추가 49개 파일 전체 디코딩/해시 검사, 자체 포함 HTML의 49개 이미지 전체 디코딩.
- 브라우저 시각 렌더링: 실행 환경의 Chromium 소켓 권한 제한으로 BLOCKED. 프론트 전체 빌드/사용자 기기/운영 API·DB는 NOT_RUN.
- 사용자 요청에 따라 이 전달 작업에서 커밋·푸시·배포를 수행하지 않음.

## 2026-11-14 — 사진 49개 기능 브랜치 반영

- 앞선 파일 전달 이후 사용자 명시적 요청으로 사진 49개와 관련 표시 오류 수정 코드의 커밋을 승인받았다.
- 대상 브랜치: feat/destination-place-model. 기준 원격 HEAD: 58dd4fedaf6a69e245265f1930341954500383f1.
- 커밋 범위: 새 사진 49개와 매핑·출처·사진 처리·관련 테스트·현재 상태 문서 7개, 총 56개 파일.
- 검증된 코드·사진은 이전 전달본과 동일하며 실제 Jest 37개 통과, SQL 600개 연결, 새 사진 49개 디코딩 확인 결과를 유지한다.
- 장소·사진의 범위와 권리 조건은 각 매핑 기록을 유지한다. 운영 배포는 이 요청의 범위에 포함하지 않는다.
