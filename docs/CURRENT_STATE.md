# Current State

## Current task

사용자가 드래그로 변경한 일차별 방문 순서를 서버에 저장하고, 저장된 순서를
기준으로 이동 시간·체류 시간·고정 방문 시간을 반영해 방문 시간을 다시 계산한다.

## Current branch

`feat/trip-place-manual-order`

## Completed work

- PR #36을 `main`에 병합한 최신 커밋 `70a5e9f`에서 작업을 시작했다.
- `PATCH /api/trips/{tripId}/days/{day}/places/order` API를 추가했다.
- 요청 DTO에 방문 순서대로 정렬된 `tripPlaceIds`와 재계산 기준 `startTime`을 받도록 했다.
- 해당 일차의 모든 TripPlace ID가 빠짐없이, 중복 없이 정확히 한 번씩 포함되는지 검증한다.
- 시작 장소가 지정된 경우 변경 순서에서도 반드시 첫 번째인지 검증한다.
- 요청 순서대로 `visitOrder`를 1부터 다시 저장한다.
- 기존 타임라인 계산 로직을 재사용해 이동 시간, 체류 시간, 고정 방문 시간을 반영한
  `arrivalTime`과 `departureTime`을 다시 계산한다.
- 변경 순서로 고정 방문 시간까지 도착할 수 없으면 요청을 거절하고 저장하지 않는다.
- `docs/API_SPEC.md`에 새 API 계약과 프론트 연동 기준을 추가했다.
- 순서 저장/시간 재계산, 고정 방문 시간 대기 반영, 불가능한 고정 일정 저장 거부
  회귀 테스트를 추가했다.

## Important decisions

- 수동 순서 저장은 일부 장소만 보내는 patch가 아니라 해당 일차의 전체 순서를 한 번에 저장한다.
- `startTime`은 시간 재계산에 필요하므로 요청 필수값으로 유지한다.
- 시작 장소가 있으면 첫 번째라는 기존 의미를 수동 재정렬에서도 유지한다.
- 고정 방문 시간은 사용자가 정한 예약 시간으로 유지하고, 그 전에 도착하면 대기한 뒤 체류를 시작한다.
- 고정 방문 시간을 지킬 수 없는 순서는 저장 성공으로 처리하지 않는다.
- 최근 검색어 백엔드는 이미 구현되어 있으므로 이번 변경 범위에 포함하지 않는다.

## Tests / CI status

- `git diff --check`: 성공.
- `./gradlew test --tests "com.nomango.nomango.service.TripPlaceServiceTest"`: 성공.
- `./gradlew test`: 성공.
- GitHub CI: 아직 실행 전.

## Remaining work

- `docs/CURRENT_STATE.md`를 포함해 변경 사항을 커밋하고 원격 브랜치에 push한다.
- PR을 열고 GitHub CI 결과를 확인한다.
- 프론트엔드에서 순서 저장 API를 연결하고, 성공 시 재계산된 예상 시간을 다시 표시한다.
- 프론트엔드의 최근 검색어 UI와 조회 실패/로그인 필요/일정 없음 상태 문구를 연결·검증한다.

## Blockers / unverified items

- 이번 백엔드 기능 작업 자체의 blocker는 없다.
- PR #36에서 기록한 Google 운영 OAuth redirect URI 등록과 전체 브라우저 로그인 재검증은
  이번 방문 순서 저장 작업과 별개의 외부 설정 작업으로 남아 있다.
