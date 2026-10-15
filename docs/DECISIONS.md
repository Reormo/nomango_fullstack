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
