# DECISIONS.md

> 장기적으로 유지해야 하는 human-approved 결정과 이유를 기록한다.
> 일시적인 진행 상태는 CURRENT_STATE에 기록한다.
>
> AI는 decision entry를 초안으로 작성할 수 있지만,
> 사용자의 명시적 승인이 없는 결정을 `APPROVED`로 표시하면 안 된다.
> 승인을 받지 않은 제안은 `PROPOSED`로 기록한다.

## Status Rules

- `PROPOSED`: 검토/승인 전 제안. AI가 스스로 사용할 수 있는 기본 상태.
- `APPROVED`: 사람이 명시적으로 승인한 결정.
- `SUPERSEDED`: 더 최신의 승인 결정으로 대체됨.
- `REJECTED`: 검토 후 채택하지 않기로 결정됨.

`APPROVED`, `SUPERSEDED`, `REJECTED` 상태 변경은 human-approved 사실을 근거로 기록한다.

## Decisions

### 2026-10-15 — Noman-Go 통합 개발 저장소 사용

**Status:** APPROVED

**Decision**
- `Reormo/nomango_fullstack`을 Noman-Go 프론트엔드와 백엔드를 함께 수정하고 검증하는 통합 개발 저장소로 사용한다.

**Reason**
- 하나의 사용자 기능이 프론트엔드와 백엔드 변경을 동시에 요구할 수 있다.
- 변경사항을 로컬 풀스택 환경에서 함께 검증한 뒤 실제 서비스 저장소에 반영하기 위함이다.

**Alternatives Considered**
- 기존 프론트엔드와 백엔드 저장소를 완전히 별도로 개발한다.
- `nomango_fullstack`에서는 프론트엔드만 수정한다.

**Impact**
- 기능 단위 작업에서 `frontend/`와 `backend/`를 함께 수정할 수 있다.
- 실제 서비스 반영 시 기존 배포 저장소와의 동기화가 필요하다.

**Approved By / Evidence**
- User approved in project conversation on 2026-10-15.

**Supersedes**
- None

### 2026-10-15 — OAuth보다 사용자 흐름 개선 우선

**Status:** APPROVED

**Decision**
- Google/Kakao OAuth 연결은 현재 우선순위에서 제외하고 사용자 흐름과 UX 개선을 먼저 진행한다.

**Reason**
- 서비스의 기본 사용 흐름과 기능 간 연결성을 먼저 개선하기 위함이다.

**Alternatives Considered**
- Google/Kakao OAuth 연동을 먼저 완료한다.

**Impact**
- 다음 기능 작업은 진입 흐름, 탐색, 내비게이션, 저장, 일정 생성 등 핵심 사용자 경험을 우선한다.

**Approved By / Evidence**
- User approved in project conversation on 2026-10-15.

**Supersedes**
- None

## Decision Template

### YYYY-MM-DD — Decision Title

**Status:** PROPOSED | APPROVED | SUPERSEDED | REJECTED

**Decision**
-

**Reason**
-

**Alternatives Considered**
-

**Impact**
-

**Approved By / Evidence**
- `PROPOSED`이면 `Pending`으로 둔다.

**Supersedes**
- None

### 2026-10-20 — 마이페이지 전면 개편 및 탈퇴 시 전체 삭제

**Status:** APPROVED

**Decision**
- 마이페이지와 모든 하위 페이지를 새로 개편하되, 1:1 문의 및 문의 내역 화면은 유지한다.
- 통계 카드와 중복 일정 관리, 화면 모드 및 위치 사용 설정을 메인에서 제거한다.
- 지난 여행은 별도 페이지로 만들지만, 화면 설계와 구현은 일정 탭 개편 시점으로 미룬다.
- 회원 탈퇴 시 사용자의 리뷰와 리뷰 첨부 사진을 포함한 개인 데이터를 영구 삭제한다. 외부 객체 저장소에 있는 사진까지 완전히 삭제되었음을 확인하는 구현/검증이 필요하다.

**Reason**
- 사용자에게 실제로 가치가 있는 여행 기록과 계정 관리에 집중하고, 삭제 정책의 데이터 일관성을 보장하기 위함이다.

**Alternatives Considered**
- 과거 여행을 현재 일정 탭 필터로만 표시한다.
- 회원 탈퇴 후 리뷰를 익명으로 유지한다.

**Impact**
- 기존 리뷰·사진·계정 데이터에 대한 파괴적 작업은 기능 구현과 별개로 안전한 검증 및 운영 절차를 갖춰야 한다.
- 현재 운영 DB 데이터를 변경하거나 회원을 탈퇴 처리했다는 뜻이 아니다.

**Approved By / Evidence**
- User approved in conversation on 2026-10-20.

**Supersedes**
- None

### 2026-10-20 — 지난 여행 독립 페이지 구현 시점 최신 승인

**Status:** APPROVED

**Decision**
- 이전 2026-10-20 마이페이지 개편 결정 중 '지난 여행 독립 페이지 구현을 일정 탭 개편 시점으로 보류'한 부분은 후속 사용자 지시로 변경한다.
- V14에서 `/mypage/past-trips`를 독립 페이지로 먼저 구현하고, 실제 종료일이 지난 개인 일정을 표시한다. 이 정보는 실제 여행 참여 또는 방문 확인을 의미하지 않는다.
- 기존 1:1 문의 화면 보존, 회원 탈퇴 시 개인 데이터와 외부 저장 리뷰 사진 영구 삭제 정책 등 다른 승인 사항은 그대로 유지한다.

**Reason**
- 마이페이지에서 과거 여행 기록을 직접 확인하는 사용자 동선을 먼저 완성하기로 개발 순서를 변경했기 때문이다.

**Alternatives Considered**
- 일정 탭 개편 이후 지난 여행 페이지를 구현한다(기존 보류 결정).

**Impact**
- 이전 결정을 삭제하지 않고 후속 변경 이력을 명시한다. 실제 구현은 V14-A 소스에 존재하지만 테스트/브라우저 검증은 별개다.

**Approved By / Evidence**
- 사용자 V14 마이페이지 개발 지시 및 인수인계서(2026-10-20); 구현 커밋 50d5bbe.

**Supersedes**
- 2026-10-20 '마이페이지 전면 개편 및 탈퇴 시 전체 삭제'의 지난 여행 **구현 시점 보류 조항만** 대체한다.

### 2026-10-20 — V15 upcoming/past travel dashboards and reversible list hiding

**Status:** APPROVED

**Decision**
- Schedule tab owns upcoming/ongoing journeys; past journey planning is shown on a separate My Page route. Both screens have a visible link to the other.
- Do not add an undated schedule tab because schedule creation requires dates.
- Add a list-removal action on each page. Its initial, explicitly non-destructive implementation hides the trip only in this browser and lets the user restore it. Never map this button to the permanent DELETE /api/trips endpoint.
- Plan/create/result subpages will be designed after both list pages are reviewed.

**Reason**
- Keep current travel planning prominent, avoid duplicated past-trip lists, and prevent accidental deletion of complete itineraries.

**Alternatives Considered**
- Duplicated past-trip tab, undated tab, permanent API deletion for a list-only request.

**Impact**
- Client-local hiding does not synchronize across devices. A server-backed archive feature requires separate data/API design.

**Approved By / Evidence**
- User's V15 two-page redesign instruction and list-only deletion follow-up (2026-10-20).

**Supersedes**
- None

### 2026-10-20 — V15.1 ticket layout and actual itinerary removal

**Status:** APPROVED

**Decision**
- Implement the user-approved two-screen travel ticket wireframe, retain shared global fixed navigation/header, visually unify nearby/upcoming passes, and use clipped take-off animation only for upcoming tickets (obey reduced-motion).
- On past tickets, remove the right-hand detachable stub and draw a torn single-ticket edge; keep the open action and an unobtrusive delete button.
- Supersede previous V15 browser-local hide: the user explicitly requested *permanent* trip deletion rather than hiding. Invoke the existing authenticated owned-trip DELETE API only after irreversible deletion confirmation; never auto-retry ambiguous deletion errors. Display errors and retain the card if the request did not confirm success.

**Reason**
- Compact ticket-based information hierarchy matches the approved wireframe; explicit irreversible deletion better matches the user's desired semantics.

**Impact**
- This changes UI behavior but not server API/DB schema. Actual deleted trip/linked records cannot be restored. Existing local hide records are no longer read by either page.

**Approved By / Evidence**
- User's approved wireframe and follow-up motion/torn-ticket request; user explicitly rejected hidden-only removal.

**Supersedes**
- 2026-10-20 V15 client-local list hiding decision, only its deletion behavior.

### 2026-10-21 — V15.2 boarding pass fidelity and folder-style edit selection

**Status:** APPROVED

**Decision**
- The attached screenshot is the direct reference for scheduled-ticket geometry. All upcoming trips use compact two-section boarding passes with perforation, barcode, recognizable aircraft and a clipped hover flight. No internal view CTA. Journey in progress displays 1일차, 2일차, etc.
- '+' is horizontally centered on the page-title line. '편집' belongs opposite the **가장 가까운 여행** section heading; past trips get edit opposite '지난 일정'. Edit toggles selection mode, with floating multi-delete button akin to saved-folder deletion, rather than ever-present trash icons.
- Past entries are single torn paper boarding passes identified as USED, without an attached right stub. Shared fixed navigation persists.

**Reason**
- Prior V15.1 cards looked like ordinary content cards, clashed with the reference and mixed viewing with destructive controls.

**Impact**
- Client-only JSX/CSS and regression tests. Existing authorized trip deletion API, server ownership checks and data schema are unchanged. Code commit never executes a real DELETE.

**Approved By / Evidence**
- Explicit user critique, screenshot, layout/position clarification and request to commit directly.

**Supersedes**
- V15.1 layout and inline-delete affordance, not the approved permanent deletion semantics.

### 2026-10-21 — V16 recommendation panorama and separate trip region selection

**Status:** APPROVED

**Decision**
- Recommendation /recommend is a discovery experience with edge-to-edge destination photographs and a bottom-left white city name plus compact editorial one-line appeal.
- Trip region selection /route-create/region reuses the *interaction* of the old recommendation city chooser: two-column catalog, domestic/overseas and geographic filters; exactly one selected city, visual selection only, and one floating Next action. No selection-count headline, confirmation, or check badge.
- /route-create is a date range page. Date draft is per-account session state; the trip is persisted only after Next in the region step using destination name from the API. Optional route optimization remains user-initiated in the later edit page; do not pretend a route was optimized just because a trip record was created.
- Preserve /route-result?id=ID; /route-edit?id=ID is reserved for the follow-up edit design.
- Coordinates are **unknown** until places provide verified coordinates; store explicit null-null for initial empty trips, never a fake map point.

**Reason**
- Discovery and creation are distinct tasks, while both need a shared verified destination catalog. Minimal controls avoid redundant status microcopy and accidental commits of unfinished trips.

**Impact**
- Direct feature-branch UI plus tests, nullable coordinate handling in the front-end; no backend schema/migration or auth weakening. Existing legacy RouteCreate logic kept temporarily for regression tests, not routed.

**Approved By / Evidence**
- User's explicit acceptance/rejection notes on recommendation design, region chooser copy, flow, and request to commit.

**Supersedes**
- Previous /route-create one-page generator UI as a routed default, pending complete result/edit redesign.

### 2026-10-21 — V16.1 picker hierarchy and fixed action feedback
**Status:** APPROVED
**Decision**
- Recommendation photo city heading top-left and larger, concise tagline separately bottom-left; avoid decorative microcopy.
- Date calendar hierarchy: tap displayed month to choose a month; tap displayed year to choose a year; retain date selection and the 3박 4일 summary.
- Render bottom actions outside route animations; selected dates must remain legible; region step Next must be prominent. Display POST failure beside the action (not far below the list). Keep duplicate write prevention and do not claim a successful save from an uncertain response.
**Impact**
- Frontend only. No server DB/schema changes, route URL change, force push or migration.
**Approved By / Evidence**
- User V16 browser review and explicit month/year, visual layout and navigation feedback.

### 2026-10-21 — V16.2 fresh creation and safe duplicate-free navigation
**Status:** APPROVED

**Decision**
- Use the shared fixed header title **일정 만들기** on both /route-create and /route-create/region; preserve existing route URLs. A newly opened date step starts blank and discards previous abandoned session dates. Draft lives only between the current Date -> Region steps; date Next has no arrow.
- Region Next returns to compact white style with subtle blue border/glow and gradual light-blue hover; no selection-count/help/check microcopy.
- Never automatically retry trip-creation POST after HTTP 5xx, network loss or invalid response. Recover only by a **read-only before-vs-after trip list** unique new-ID match and proceed to confirmed saved itinerary. If uncertain, block duplicate POST and surface status and schedule-list path.
**Reason**
- Consistency and clarity, plus real-world unsafe ambiguities from creation POST and the previous V16.1 failed Jest status expectation.
**Impact**
- Frontend UI, independent creation logic and regression tests only. No backend/schema modification or existing user trip mutation.
**Evidence**
- User screenshots and V16.1 local full-Jest log, plus explicit change instructions.

### 2026-10-21 — V16.3 no-coordinate initial trip responses
**Status:** APPROVED (server bug fix for observed blocked itinerary creation)

**Decision**
- A newly created trip may legitimately have unknown starting coordinates. The `Trip` entity/DTO permit nullable `Double`, so `TripResponseDto` must not unbox nullable coordinates into primitive `double`. Respond with `mapType: null`, `routeUrl: null` until both coordinates are available. Preserve preexisting map-provider and URL behavior for valid non-null coordinates.
- Protect trip create and list paths with JUnit regression tests for nullable coordinates; no fabricated location and no DB migration.

**Reason**
- Screenshot showed POST /api/trips 500 for explicit null latitude/longitude; DTO constructor definitely NPEs during result creation due to auto-unboxing (transactional create may roll back). This is a direct server defect, not a frontend retry or UX issue.

**Impact**
- Backend response DTO and tests only; no stored trip mutation, front-end change, or schema alteration. If a subsequent HTTP 500 persists after backend restart, obtain server stack trace and check local table constraints.

### 2026-10-21 — V16.4 read-focused itinerary detail with two viewing modes
**Status:** APPROVED

**Decision**
- Present a compact trip summary and three top actions: primary `경로 최적화`, separate `지도 보기` and `편집하기`. Optimize by explicit day selection/confirmation, not auto-generating or silently rewriting every day. Clearly defer dedicated map and edit functionality to later phases.
- Place **only** two labeled view controls directly above day content: `목록형` with a thin list icon; `버튼형` with a thin squared-grid icon. No heading `일정 보기` and no adjacent `15일`/day-count label. List is default under eight days; tabs with horizontal day scroller are default for eight or more days; manual switch is always available.
- Keep `/route-result?id` URL, global fixed header/footer, backend read model and owned-trip API. New detail component replaces routed legacy composite; do not delete legacy files before the distinct editor/map pages are designed and migrated.
- Ensure a saved trip origin is known from nullable coordinates or a per-day start point before enabling optimization. Expose its **actual** nullable coordinates through additive TripResponseDto fields rather than synthesizing a location. On POST uncertainty, never automatically retry.

**Reason**
- Optimizer is the service identity, while two view modes solve the long-itinerary navigation problem without overcomplicating a short trip. Isolating map and edit responsibilities keeps the read screen simple.

**Impact**
- React route, new read UI + tests, additive owned trip JSON fields + regression. No schema migrations, existing-data rewrites, or force push.

**Evidence**
- User approved interactive plan and explicit two-item typography/icon feedback.

### 2026-10-21 — V16.4 day add affordance and inline title rename
**Status:** APPROVED
**Decision**
- Preserve the previously approved detail UI while putting a '+' at each day card top-right and its place count beside the date.
- Make the trip title tappable for inline rename, with explicit save/cancel through an authenticated title-only endpoint. All other trip fields remain unchanged.
- The day add entry should retain which day is targeted once V16.5 is implemented; do not link to an unimplemented page.
**Reason**
- Day-level entry improves discovery of place editing; title can be renamed in context.
**Impact**
- Scoped UI and PATCH endpoint/tests only, no schema or map/editor redesign.
**Approved By / Evidence**
- User's explicit two requested V16.4 changes on 2026-10-21.
**Supersedes**
- V16.4 day-count placement and read-only trip title only.

### 2026-10-21 — V16.5 editor vs optimization and pinpoint UX
**Status:** APPROVED
**Decision**
- Separate everyday itinerary editing from the optimizer. The editor exposes places, memo, optional departure/end times, planned visit time and `이 시간에 꼭 방문` for reservations; default stay/travel parameters are not routine editor controls.
- Route optimization is a dedicated day-scoped screen with `빠르게 정렬` (distance-based, no hard reservation constraint) and `꼼꼼한 최적화` (time-ordered consecutive departure/fixed-booking/end pinpoints). The careful workflow automatically recommends waypoint segments and visit order, then permits manual within-segment reorder and cross-segment drag/drop before a detailed preview. Manually designated segment choice remains a constraint.
- Each place has a 60-minute initial stay which users may edit; each consecutive travel leg has a self-estimated default and optional user override. Do not use paid Google Routes API. The distance-based 3-mode travel model is a **provisional estimate subject to validation**, not a claim of official actual transport time.
- Warn inside the affected segment for expected booking delay and possible increased travel after moving; allow preview even with warnings. Detailed preview uses a compact Before/After switch; Before shows only saved visit times, After shows all estimated travel/stay/wait/visit times. Confirmed application must not silently overwrite the manual itinerary.
- On trip detail, retain spelled-out `목록형/버튼형` until an optimization version exists; then show compact icon-only view selector left of `직접 만든 일정/최적화한 일정` switch. Place rows show memo when present, not addresses.
**Reason**
- Routine planning should be simple; advanced timing and segment decisions belong to an optional opt-in optimizer with clear comparison and original protection.
**Impact**
- Current implementation uses frontend-only optimization snapshots pending approved server-side version storage; this technical bridge is NOT an approval to change DB schema or imply cross-device synchronization. Existing mutating backend `POST .../optimize` must not run for read-only preview.
**Approved By / Evidence**
- User's explicit V16.5 repeated design feedback and instruction to stop prototypes and implement (2026-10-21).
**Supersedes**
- V16.4's inline direct optimizer flow, but preserves the V16.4 detail page and title actions.

### 2026-10-21 — V16.5 detail-matched editing refinement
**Status:** APPROVED
**Decision**
- Editing is an inline mode of the trip detail page, not another itinerary screen with near-identical optimizer controls. Preserve trip summary, date cards, list/button switch, and per-day '+'; swap only editing actions such as sortable place rows, pencil, and done.
- Place names on detail and in edit must link to the existing place detail page using saved Place ID, not TripPlace ID. Editors should be compact, with small memo input and simple expand/save/cancel controls; do not repeat optimizer CTA or duplicate day departure/arrival fields in edit.
- Dragging a new first place should transfer the start designation in the same atomic server update. Manual reorder should not rewrite user-entered visit clock times. Keep fixed booking/start invariant.
**Impact**
- `/route-result?edit=1` canonical editing, legacy `/route-edit` redirect; new manual reorder endpoint; code/test adjustments with no schema changes.
**Evidence**
- Explicit user follow-up requesting a seamless edit state, detail links, simplified form, removal of duplicate time controls, and first-stop drag bug fix.

### 2026-10-21 — V16.6 dated place basket and collection ordering
**Status:** APPROVED
**Decision**
- Use a dedicated day-aware place picker linked from the trip day '+', with all days selectable above the trip-region-only search and existing PlaceCategory's 7 filters.
- One horizontal '내 장소에서 찾기' strip: '내 숙소' independent view first, '좋아하는 장소' second, then every ordinary folder sorted descending by actual number of matching destination places. Blue borders only for destination-relevant folders. The '나만의 장소' creation/list is postponed; it is not surfaced in the current release. Do not invent recommendations or recent-saved tabs.
- Cards use place photo/name and real likes, average review rating (when present), review count, with separate navigation to place detail and selection. Day-specific baskets persist when changing days; selected-place chips and single day-scoped CTA stay fixed above bottom navigation. Confirmed sequential adds go back to selected day's inline editor; uncertain mutations are not retried.
**Reason**
- Users often choose a hotel first, and foreign-region favorites should not confuse a trip to another destination. The picker should encourage deliberate day-by-day collection without exposing an unnecessary map or new personal-place service.
**Impact**
- Added authenticated place-picker route/React model and aggregate average rating read field; no new DB tables, no paid external maps/routing, and no new place recommendation model.
**Evidence**
- User's requested UX and explicit direction '장소 추가 페이지 커밋해'.

### 2026-10-21 — V16.6 장소 추가 화면 후속 디자인 확정
**Status:** APPROVED
**Decision**
- 장소 추가 페이지는 공통 헤더의 단일 뒤로가기를 사용한다. 자체 헤더/두 번째 화살표를 제거한다.
- 첫 화면은 기존 '내 숙소'가 아니라 여행 지역의 `전체` 장소 목록으로 시작한다. 해당 목록 선택 칩은 저장한 장소/폴더 목록보다 앞에 배치하며, 저장 숙소/좋아요/지역순 폴더 기능은 유지한다.
- 일정 상세 ↔ 장소 추가 진입/복귀는 기존 subpage 좌우 전환을 재사용한다.
- 장바구니는 **선택이 있을 때만** 바텀 네비게이션 위에 표시하고, 선택 수가 0이 되면 부드럽게 아래로 숨긴다. 화면 하단에 언제나 비활성 CTA를 두지 않는다.
**Evidence**
- User-provided 2026-10-21 local desktop/mobile viewport screenshot and feedback on duplicate back arrow, empty initial hotel view, obstructed bottom action and animation.
**Scope**
- UI/style/route transition/session state and tests; no backend contract or schema changes.

### 2026-10-21 — V16.6 dated editing and cleanup
**Status:** APPROVED
**Decision**
- Detail date header uses `편집`, not plus; selecting it enters the existing inline edit mode at that day and auto-opens its first place editor. Edit mode keeps plus for a full place-selection screen, with adjacent trash toggling per-day multi-selection and folder-style animated floating delete. Separate confirmation and a scoped batch-delete endpoint protect against accidental cross-trip/data-source deletion. First-stop `시작` label belongs under visit-order number.
- Detail read mode places visit clock before order bubble and star review-writing affordance at former clock location; use existing `/detail/review?id` route. Picker supports colored hearts and star summary `0.0(0)` for no reviews. Unrelated folders stay reachable but become visually subdued instead of the previously emphasized relevant-blue-border solution.
**Impact**
- Frontend detail/editor/picker/tests; backend TripPlace batch delete DTO/controller/service and service tests; MOCK API parity. No db migration.
**Evidence**
- User-directed UX changes and uploaded failing Jest transcript (2026-10-21).

### 2026-10-21 — trip picker shared pending selection and optional visit clocks
**Status:** APPROVED
**Decision**
- Place review shortcut has no border and includes a small '리뷰' caption. Day header clock plus question mark toggles only the presentation of visit times with a short slide of the number column, independently for each day.
- Place picker card selection is one small '+' changing to blue ✓ with motion. Uncommitted selection persists while switching day tabs. Pressing '담기' writes the selected places only to the currently active day, without repeating existing memberships there.
- A selected-place-only map with auto-fit was proposed for discussion but is not implemented or approved in this commit.
**Scope**
- Frontend session draft bumps from v2 to v3; no new backend contract, schema or map service.

### 2026-10-21 — Shared place selection across days, duplicate confirmation, manual clock semantics
**Status:** APPROVED for picker/time UX; Google Maps provider selected for next phase
**Decision**
- Trip place picker My Hotels must include saved STAY places AND stays already on any day of the current trip, irrespective of folder membership.
- Support multiple checked days and add current selected places to *each* checked day. Same day/place duplicates are allowed with explicit conflict warning and user confirmation; no silent drops. Keep the picker open after successful adds. Temporary return-to-editor CTA above the footer disappears after 2 seconds or direct follow-on interaction; the global header still permits return. Compact date chips and cart.
- Editor must support clearing a visit time (real null, not omission), quick clock choices, time-based ordering when a user changes a clock, and a fixed-time checkbox on the first stop. Both '?' controls open by hover/focus. A fixed first point represents a departure-time anchor and must be allowed by backend timing/optimizer endpoints.
- Google Maps for place picker is only a spatial aid: markers for selected places, center first pick, fit to all when multiple; NOT a request for Google routes, exact travel durations, recommendations, or Places searches. Do not claim free usage; API key, browser-referrer restriction, billing & quotas require setup before launch.
**Implementation evidence**
- Same feature branch commits and tests authored; local Jest/Gradle/browser integration still pending.

### 2026-10-21 — Picker duplicate awareness and distinct inline editing controls
**Status:** APPROVED (user UX); minute-precision interpretation requires browser review

**Decision**
- Permit unchecking all selected days in the place picker, show an understated existing-day check without silently selecting it, and require explicit duplicate confirmation with prominent day headings after the user taps `선택 완료`.
- Preserve top action placement across detail/edit: `경로 최적화` then `지도 보기` and `편집하기/편집 완료`; use a subtle card-surface distinction for edit mode.
- Simplify visit editing to -1 hour/-30 min/+30 min/+1 hour/clear, and a custom three-segment 오전·오후/시/분 arrow picker with hold-to-repeat; explain that fixed visit times assist careful optimization.

**Implementation boundary**
- Existing backend visit times are `HH:mm` in the current frontend contract. The user's example `12:00:01` suggests seconds; no second-precision storage or API/schema change is silently introduced here. Browser review can determine whether seconds are truly intended.
- Google Maps and production DB/deployment are not part of this change. Frontend tests authored; local Jest/build/browser not yet executed.

**Evidence**
- User's explicit 2026-10-21 follow-up UX instructions and succeeding backend Gradle test transcript.

**Supersedes**
- Previous place-picker final-day selection guard, old visit clock presets and edit-mode top-action layout only.

### 2026-10-21 — Global trip visit deletion and edit canvas refinement
**Status:** approved UX, implemented on feature branch; validation pending

**UX decision**
- Clicking a trash icon on any edit day enters a single deletion-selection mode for the whole trip. All days show checks; one shared floating count/button and a grouped per-day confirmation operate on explicitly checked associations. Every trash switches to '완료' to exit. Entering selection mode switches day navigation to list so all rows are visible.
- Do not automatically mark all places as deleted. Only explicitly checked trip-place association IDs are deletion targets.
- Edit screen uses a subtle blue canvas/gutters, not blue-filled summary/day cards. Remove the redundant explanatory paragraph below the actions.
- Place picker retains session-persisted actions and basket but resets day target(s) on reentry. Unchecking all days removes faint preexisting check cues; omit the added no-day hint.

**Safety/contract**
- Preserve the per-day authorized delete endpoint, validate fresh trip-place/day mapping before writing, and block blind retries after a potentially partial mutation. No Place or folder deletion, no deployment or schema change.
- Previous two Jest failures have concrete local logs; regression code amended but post-change tests not executed here.

**Supersedes**
- Per-day isolated deletion mode/individual deletion dock and prior blue card styling. The underlying day-scoped backend endpoint remains unchanged.

### 2026-10-21 — Finalization criteria for V16.5 optimizer page
**Status:** user requested completion, frontend implementation committed; tests/browser approval pending

**Approved scope retained**
- Quick distance-based ordering vs reservation-aware careful segments; pinned start/end/fixed visits, manual segment and stay/travel adjustments, Before/After comparison, explicit application and immutable manual trip, local optimized-version storage pending a separate authorized backend contract.
- Self-estimated distance/movement time only; no paid Google Routes, no claim of real transit ETAs or global optimality.

**Implementation decisions in this iteration**
- Quick mode does not simulate fixed booking waits. Add bounded 2-opt to nearest-neighbour and preserve manual baseline where identical endpoints yield shorter direct-line distance.
- Show transparent Before/After estimated distance/time indicators and explicitly distinguish estimate from real routes.
- Provide non-drag reordering/segment selection, with day-change resets but preservation across mode toggles within the same day.
- Require warning acknowledgment when booking constraints are skipped, estimated reservations are late, deadline overruns, or after-midnight estimates occur; prevent applying a result while `Before` is displayed. Keep manual trip source untouched, preserving separate browser-local optimized snapshots.
- Changes to coordinate/name in the underlying itinerary make prior snapshots stale.

**Validation boundary**
- Frontend tests authored/modified; full Jest, build, integration and real-browser validation remain NOT_RUN for this new code. Cross-device persistence and map/routing API integration not approved.

### 2026-10-21 — Optimizer UX and per-segment time explanation refinement
**Status:** approved by user for feature implementation; remote implementation done; runtime/browser validation pending.

- Use a single global header for optimizer, renamed `경로 최적화`, not a second page title/back arrow.
- Present current trip title and single-day choice compactly; quick vs careful modes use user-provided descriptions and visibly different colored icons; warn prominently whenever quick mode ignores reserved visits.
- Use the same three-part clock arrows as the visit editor for global desired departure/arrival and for optional segment departure/arrival constraints; show the chosen day's start and last destination, with matched panel sizing. No native time picker or paid routes integration.
- A careful mode segment is automatically arranged from **fixed/booking pinpoints** plus best-insertion of free stops, not simply copied in saved order. Users may modify both endpoint stays and optional segment departure/arrival time targets. Booking times are not editable from segment desired-time fields and remain fixed anchors. Shared interior pin dwell edits propagate to adjacent segments; final endpoint dwell does not change its arrival deadline.
- Present actual available time vs separate start/intermediate stays + estimated transit + departure wait. An earlier segment's accumulated delay must be distinguished from the segment's own time-window deficit rather than reporting the aggregate as directly caused by the named 7-km pair.
- Visit clock edits do not automatically re-sort manually arranged visits. Preserve the mounted itinerary during readback to reduce scroll resets; protect existing mobile/touch and keyboard behavior.
- Continue to keep original itinerary untouched while optimizing and store proposed optimization per account/browser only. No assumed real-world ETAs or new billing. Post-commit tests/build/browser approval pending.

### 2026-10-21 — Empirical provisional travel-time calibration after UX-only commit
**User decision:** no transport-mode selection control. A straight-line hop <= 1.2 km follows the walking fallback; above that uses one automatic generic urban estimate. Do NOT imply actual walking, taxi, subway, ferry, or Google Maps route data were queried.

**Observed sample and derivation (user measured Google Maps lengths/time; straight-line values were rounded examples used in the earlier discussion, not route API outputs):**
- Walking observations IDs 1–3: estimated straight-line km 0.20/0.26/0.41; user measured route km 0.35/0.45/0.60 and travel 5/7/9 min. Mean road/straight ratio = 1.648 => **1.65**. Assumed walking speed **5 km/h** (rough adult baseline; compare Naismith's-rule 5 km/h and adult measured 5.15 km/h); +1 min allowance for short-trip friction.
- Ordinary urban examples IDs 5, 6, 7, 9, 10, 11, 13, 14 with representative measured times 10/25/14/13/20/41/36/150 min (for IDs 6 and 13, arithmetic mean of user-provided taxi/subway times). Measured route lengths 1.6/7.4/2.4/6.9/8.4/16/21.9/51.5 km; comparison straight-line km 1.25/2.14/2.35/4.22/5.75/10.91/15.65/26.71. Ordinary mean detour ratio 1.706, 1-value-each-tail **trimmed mean = 1.528 => 1.53** to reduce harbor/island extremes. Generic 30 km/h is an explicit engineering assumption, not a measured speed; residuals `measured_time - straight_km * 1.53 / 30 * 60` have trimmed mean **6.92 min => +7 min**. This is a small, mixed-mode convenience estimator, not a claim of transit route precision.
- Exclude ID 4 ferry (26 min) and ID 8 Peak Tram (83 min) because these contain specialized crossing or attraction/wait time, and ID 12 (142 min) because the transport mode is unknown and may represent walking. Still report them as known outlier caveats. IDs 6 and 13 have sharply different taxi/subway options; applying one estimate can fail badly on such routes.
- Implementation: `ceil(straightKm * ratio / speedKmh * 60 + allowance)` for nonzero km. Walk ratio/speed/+minutes = **1.65/5/+1** for <=1.2 km, urban = **1.53/30/+7** for >1.2 km. Distance cutover intentionally allows an immediate fall in estimated time because the automatically presumed transport changes (no manual mode choice). `travelTime` manual override still takes priority.
- References for rationale (published sources; coefficients themselves are NOT claims made by any of these papers):
  - Geoff Boeing, *The Relative Circuity of Walkable and Drivable Urban Street Networks* (2018), https://geoffboeing.com/publications/relative-circuity-walkable-drivable-street-networks/
  - Kim et al., PLOS ONE (2025), *Implementing dynamic distance-time conversion factors through real-time traffic data for enhancing urban mobility and service accessibility in South Korea*, https://doi.org/10.1371/journal.pone.0330266
  - FHWA *Federal Highway Administration University Course on Bicycle and Pedestrian Transportation*, walking design speeds ~1.1–1.2 m/s, https://www.fhwa.dot.gov/publications/research/safety/pedbike/05085/chapt11.cfm
  - *The 15-minute city for all?* (2022/2023), dry adult walking speed measured ~5.15 km/h, https://doi.org/10.1016/j.jtrangeo.2022.103521
  - Tahmasbi & Haghshenas (2019), *Public transport accessibility measure based on weighted door-to-door travel time*, accounting for walking/waiting/in-vehicle time, https://www.sciencedirect.com/science/article/pii/S019897151830214X
- This sample is not independent validation: urban examples' arithmetic-mean absolute error changes from 16.13 minutes in the old estimator to ~13.13 minutes under new coefficients on eight included examples. The island-long 14th sample is still substantially underestimated, and any unmodeled special crossing can be wrong. The displayed value must remain a clearly labeled estimate.
**Verification:** authored tests only; Jest/build/browser NOT_RUN in the assistant environment.

### 2026-10-21 — Editing guard after applying optimization
**Status:** User-approved UX implemented to feature branch; local validation outstanding.

- Treat quick optimization as a one-tap operation. Per-visit stay minutes belong to the editable original itinerary and are propagated into both optimizer methods through existing `stayDuration`; no quick-mode per-visit controls. Default dwell 60 minutes when missing. Existing REST schedule PATCH (1–1440 min) and own-trip authorization remain unchanged.
- In quick mode without any fixed-time visit, display a compact start/end/intermediate-count summary plus a prompt and direct link to edit saved per-visit dwell. Fixed-time trips retain the more important booking warning instead.
- Store the mode together with each browser-local optimized snapshot. The user may edit even after optimization, but must acknowledge a warning when editing from the active optimized view. Quick = standard warning, careful = red warning emphasizing fixed bookings and optimized ordering. Legacy mode-unknown snapshots receive the stronger warning to avoid false reassurance. Distinguish *opening* an edit from *saving a source change*; only a true source change can stale a cached optimized preview. Direct/manual editing does not prompt unnecessarily; cancel and Escape preserve current view; confirmation navigates to original editing, retaining the selected version for return.
- No backend schema, location transport-selector, paid API or main branch changes; actual Jest/build/browser validation pending.

### 2026-10-22 — Separate editing sources for original and optimized trips
**Approved by user:** A warning followed by the same original editor is not acceptable. `직접 만든 일정` and `최적화한 일정` are distinct versions with distinct editing storage, while both versions must be switchable from the editing screen.

- The original editor keeps backend persisted TripPlace operations (visit clock, stay, memo, manual order, additions/deletions). The optimized editor stores browser-local independent changes only (time/stay/memo/order), prefilled from **optimized visit rows** rather than source visit values, plus saved segment stay overrides. No silent POST/PATCH to original itinerary.
- The active optimized version's editing warning remains (quick standard / careful red), but its action means *edit the optimized version*, not *open manual source edit*. Switching manual editor to optimized editor requires acknowledgment too.
- Version navigation uses explicit query state `edit=1&version=optimized` for browser back/refresh and a visible `편집 일정 버전 전환` control. Optimized days not yet created or stale display read-only guidance, never impersonate a source edit.
- Never pretend that changing an optimized snapshot's order/time is an automatic rerun of route calculation. Mark locally adjusted optimized rows and recommend fresh optimization to refresh travel predictions and appointment slack. Pinned start/end are not reordered by optimized quick controls.
- Existing browser-local cache remains account-scoped, version=1 (compatible); new optional properties are ignored by legacy snapshots. Backend schema and API remain unmodified. Regression tests added, post-commit local verification outstanding.

### 2026-10-22 — V16.6 user-confirmed itinerary parity and navigation
- Original and optimized itinerary editing must have visually consistent visit rows while maintaining **separate write boundaries**: original edits use existing backend API, optimized edits remain browser-local via versionStore. Dnd-kit drag to reorder instead of optimized up/down arrows. Optimized local add/delete applies only to snapshot, with pinned start/end; catalog query reuses public place API but does not persist TripPlace records. Browser-local cache version stays v1 compatible.
- Original editor start badge removed. Fixed visits use yellow sequence and "고정" under number. Time/stay summary shown only if an original visit has explicitly stored time or nonzero stay; absent other field presented as placeholder. Text edit control instead of pencil.
- Original and optimized warning prompts on optimized entry: quick caution / careful red; only cease after first real persisted optimized change (`manuallyEdited=true`), not merely opening/saving unchanged editor. Blue and yellow helper notices stay visible until the user dismisses each with X.
- Current itinerary title rename input matches h1 typography, saves blur/Enter and cancels Escape; dedup from user's read-only trip list under a suffix rule, then only title PATCH. Race/ambiguous mutation handling inherited from earlier page. Title suffix allocation is best effort client-side and can be raced by concurrent writers unless backend constraint is added separately.
- Both switching controls use horizontal sliding selection indicator and low-amplitude day content animation, reduced-motion honored. Day visit time control uses clock icon plus iOS-like sliding switch; detail back stack deterministic, PDF/share uses already-existing Header modal and export worker (real-world QA pending).
- Historical page removes USED stamp and replaces return arrow with ticket glyph; red edit and blue finish on both MySchedule/PastTrips. Place picker faint check reflects **every** targeted day, not a singled-out currently viewed day. "Automatic calculation" text instead of ungrounded "AI" claim.
- Safe local default is live API, not demo/mock. Mock requires explicit REACT_APP_USE_MOCK=true, local env settings never committed.
- User-authorized direct commits to current feature branch. Regression tests drafted but **NOT EXECUTED** in connected tool session. Actual browser, auth, PDF, shared version UI, drag and stay persistence must be checked on local frontend/backend. Do not mark release-ready until user verifies.

### 2026-10-22 — V16.7 UX corrections (user approved)
- On desktop only, mobile-width shell reduced 390 -> 374 CSS px; no narrow mobile breakpoint reductions. Home rails right-edge bleed applied equally to trip tickets, TOP10 cities and hot places; ticket notches and their outlined semicircle intentionally removed.
- Trip continuation remains a deep link to the specified trip's detail; pointer-capture gesture bug fixed so click is not swallowed. Home entire schedule links to primary `/schedule` route (not secondary `/my-schedule`) and footer categorizes legacy `/my-schedule` as 일정 too. From Home both view schedule and start trip creation have a rightward entry transition. Ranked preview hot-place images cannot link to fake detail IDs, so use name search; live items use true detail IDs.
- Editing from detail defaults to original for days with no real saved optimized version. Do not warn/edit an unrelated day because another day has an optimized snapshot. Original empty visit meta must not render a decorative blank row. Folder *success* notices fade and clear; unresolved errors remain visible for retry.
- Search title, clock long-hold affordance, and MyPage folder first/reorder are approved. Tests/real browser must verify React strict mode, actual click/drag target, link destinations and modal timers; only user runtime evidence counts.

### 2026-10-22 — Confirmed folder feedback on place detail
- FolderSelectModal creation/membership success notices fade, but place-detail **persistent bottom success** lives independently in `PlaceSavingFeedback`. Both must fade; failure, unknown mutation result, and retry controls never auto-dismiss. Editorial rank photos can open name search; synthetic demo IDs must never be used for detail routes.

### 2026-10-22 — Keep itinerary display and version selections stable

**Status:** APPROVED

**Decision**
- On the same trip, the list/button display and manual/optimized itinerary version retain the user's explicit choice when entering or finishing editing. Editor navigation, data refresh, and bulk-delete selection must not silently change these switches.
- The existing safety fallback remains: when a selected day has no saved, valid optimized version, its editing workspace is the manual source editor, but leaving that editor must restore the user's previously selected detail version. Explicit in-editor version changes persist only when the user commits the switch; cancelling an optimized edit warning leaves the choice unchanged.
- An external deep link to edit one reserved visit may initially reveal that visit's day in the tab view when no display preference has been chosen.
- Same-trip `/route-result` query changes must preserve the mounted page; switching to another trip ID must reset the route boundary.

**Reason**
- Editing is a workflow operation, not consent to change the user's display or itinerary-version preference.

**Impact**
- Frontend state, route boundary key, and regression tests only; no persisted TripPlace API writes, optimized snapshot schema changes, or backend/DB changes.

**Approved By / Evidence**
- User's explicit switch-persistence bug-fix request (2026-10-22).

**Supersedes**
- Automatic list/tab/version resets within the earlier V16.6/V16.7 edit navigation implementation.

### 2026-10-22 — Persist itinerary switches per trip with manual/list defaults

**Status:** APPROVED

**Decision**
- Restore the last user-selected **list/button layout** and **manual/optimized version** whenever the same authenticated account opens the same itinerary from the full schedule list, including after page remount or reload.
- Keep these two preferences independently in browser-local per-account/per-trip storage. They are browser-specific and do not sync between devices. Do not silently change choices on edit entry/finish, a data refresh, or an unoptimized day's original-edit fallback. An explicitly confirmed switch inside the editor and a successfully applied optimization can update the last-used version.
- When no saved preference exists (e.g. after clearing browser site storage), default to **목록형 + 직접 만든 일정**, for short or long trips alike. When no optimized snapshot remains available, show the manual version safely instead of inventing an optimized itinerary. A reservation deep link does not alter the stored viewing layout.

**Reason**
- Users expect the app to remember the way they last viewed each individual trip, rather than resetting the switches after returning to the full schedule list.

**Impact**
- Browser `localStorage` preference helper, itinerary detail/optimizer UI and associated regression tests. No changes to optimized draft persistence, server trip content, backend schema or deployment. Clearing only cookies may not delete `localStorage`; users must clear site data/storage to reset saved preferences.

**Approved By / Evidence**
- User correction to the previous switch behavior (2026-10-22).

**Supersedes**
- V16.7.1's session-only switch-persistence behavior and earlier automatic long-trip tabs / default optimized view.

### 2026-10-22 — Home rail polish, editable trip dates, optimized editing parity and review display

**Status:** APPROVED (requested UX and behavior; runtime acceptance pending)

**Decision**
- Desktop app canvas should narrow further from 374px; home horizontal rails should have no conspicuous left/right blank corners. Continuation cards should have symmetric side spacing and fine airline ticket tear-line accents without returning semicircular holes. Mouse dragging should release smoothly and respect reduced-motion.
- The itinerary's date range should have an edit pencil and animated calendar modal, with a floating submit button when valid changed dates are selected; close by X/outside click/Escape. Date changes must preserve server-owned trip metadata and cannot orphan visits when shortening.
- An optimized editor's day heading shows `빠른 정렬` or `최적화` based on saved mode. Its place add and delete entry points should match manual editor affordances but modify only the optimized draft. Existing optimized-place additions remain locally scoped pending safe server syncing.
- Confirmed trip deletion should not show a count-based success toast. Do not treat focus-driven stale list refresh as authoritative after an explicit delete.
- Reviews should identify authors to readers by their profile nickname; prevent casual repeat reviews for the same user/place with a clear edit-existing message. A server-side 409 guard is a first step, not a guarantee against concurrent requests without a separately approved constraint/migration.

**Impact**
- Frontend UI, existing owned-trip update API, review service response/guard and regression tests; no destructive migrations or deployment. All runtime verification remains outstanding for this batch.

**Approved By / Evidence**
- User's Chrome screenshots and explicit follow-up requirements (2026-10-22).

### 2026-10-22 — Cross-device optimized-trip persistence architecture

**Status:** PROPOSED (implementation and data rollout pending)

**Decision**
- Store optimized drafts under authenticated trip ownership on the backend so that the same account can view and edit the same optimized versions across devices. Prefer day/version-scoped server records with source snapshot fingerprint and conflict/version control, plus migration of existing local-only drafts; never silently copy an optimized edit into manual source TripPlaces.
- Keep `list/button` and `manual/optimized` presentation preferences per browser, as already approved.
- Final database representation, safe upgrade path, local draft reconciliation and concurrent editing policy must be verified before activation; no schema migration or auto-sync is claimed in this code batch.

**Reason**
- Users expect itinerary content to be account-owned across devices while display preference remains a personal browser setting. Conflating them would lose plans or change manual source records unexpectedly.

**Impact**
- Future owned-trip API, backend persistence, migration/data safety checks and browser upgrade. Existing V16.8 optimized edits remain browser-local until delivered.

**Approved By / Evidence**
- User explicitly requested the cross-device outcome on 2026-10-22; this exact storage design is not yet approved.


### 2026-10-22 — Optimized drafts are independent itineraries (supersedes source-invalidates-draft)

**Status:** APPROVED

**Decision**
- The manual itinerary is a one-time starting point for creating an optimized itinerary, **not a parent whose later mutations invalidate or lock that itinerary**. After generation, an optimized itinerary can be reordered, have places added or removed, and have its timings and notes edited independently.
- Persist an independent snapshot of source-place data in each browser-local optimized draft; preserve historical optimizer output when the original source changes. Treat a changed source signature as an **informational warning about the old optimization calculation**, never an editing lock. Do not silently overwrite either version with the other.
- When viewing the optimized version, entering edit on a day with no saved optimized version stays in the optimized workspace and describes the absence; it must not force the manual editor. The user may create a new optimized version for that day through the optimizer first.
- Optimized-only place selection may target multiple days but must update only those already having their own optimized draft. Keep the version and past-trip origin in routes and Back navigation.

**Reason**
- Both versions represent independently editable plans. A dependency on live manual TripPlace IDs created false data loss and navigation bugs.

**Impact**
- Frontend local draft storage and read model, editor/picker, back navigation and regression tests. A future server storage solution must retain version independence and preserve local data during migration. No database schema or existing user trip data changed.

**Approved By / Evidence**
- User's explicit correction and browser findings (2026-10-22).

**Supersedes**
- Earlier V16.6/V16.7 rules that hid or disabled optimized plans when original trip records changed.

### 2026-10-22 — Home endpoint gutters and navigation origin

**Status:** APPROVED

**Decision**
- The first and last ranking photos have visible horizontal padding at the start/end of the carousel. That gutter travels with scroll content; it is not a permanently empty panel corner. Use a continuous damped drag release settling exactly on a card snap point.
- Opening a trip from PastTrips stores the origin for the detail/edit/back flow and restores that list on Back. The global back action for the optimized place picker must retain optimized version, rather than reopening the original editor.
- Owned review cards show the reviewed *place's* verified thumbnail separately from any review attachments; provide server place location metadata for verification.

**Impact**
- Home carousel and CSS, detail/picker/header routing, personal review DTO/query/thumbnail. Runtime visual acceptance remains pending.

### 2026-10-22 — Home scrollbar motion and ticket cutouts

**Status:** APPROVED (source committed; browser acceptance pending)

**Decision**
- Mouse dragging cards and dragging or operating their horizontal range scrollbars share a damped spring-like settling animation to the correct card snap point. The scrollbar thumb follows its user's pointer directly while the photos/itinerary cards ease to the thumb target. Native touch behavior, no-animations accessibility preference and click-versus-drag handling must remain intact.
- Boarding pass cards in **이어서 계획하기** again use symmetric semicircular edge punch-outs, with their center precisely on the seam between an upper pale-blue area and a lower white ticket footer. Render the dashed tear line at that same physical seam without shifting the flex layout. Retain equal outer horizontal card margins.

**Reason**
- Smooth, predictable scrollbar interaction should feel consistent with direct card dragging, and the ticket's visual perforation and edge cutouts must correspond exactly to its two-tone color boundary.

**Impact**
- Home carousel hook, Home CSS and Home tests only. An unrelated previously failing assertion is aligned to the existing optimized-version independence policy. No backend, API, migrations, deployment or manual/optimized itinerary changes.

**Approved By / Evidence**
- User request and latest uploaded test/build logs (2026-10-22).
