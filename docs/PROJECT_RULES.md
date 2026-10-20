# PROJECT_RULES.md

> Noman-Go 통합 풀스택 프로젝트에서만 적용하는 규칙을 기록한다.

## Repository / Base Branch
- Repository: `Reormo/nomango_fullstack`
- Default branch: `main`
- Branch naming:
  - `feat/<feature-name>`
  - `fix/<issue-name>`
  - `chore/<task-name>`
  - `docs/<task-name>`

## Stack
- Frontend: React 19, react-scripts 5
- Backend: Java 17, Spring Boot 3.5.x, Spring Security, JPA, Gradle
- Database: MySQL 8.4
- Infra / Deployment:
  - `nomango_fullstack`은 프론트엔드/백엔드 통합 개발 및 검증 기준 저장소로 사용한다.
  - 실제 서비스 반영 시 기존 프론트/백엔드 배포 저장소와의 동기화가 필요할 수 있다.

## Source of Truth Documents
1. `AGENTS.md`
2. `docs/PROJECT_RULES.md`
3. `docs/CURRENT_STATE.md`
4. `docs/DECISIONS.md`

## NomanGo 개발·검증 피드백 루프 (사용자 승인: 2026-10-20)

**이 프로젝트에 한해 ChatGPT GitHub DIRECT 방식을 기본으로 한다.** 기존 일반 ChatGPT PATCH 기본 규칙을 이 저장소의 승인된 UI/UX·기능·테스트·관련 문서 작업에 적용하지 않는다. Codex의 로컬 DIRECT 개발 정책이나 범용 하네스의 타 프로젝트 규칙은 그대로 둔다.

1. ChatGPT는 매 작업 전 원격 브랜치 HEAD, 관련 코드, 이 규칙 및 사용자 로그를 확인한다.
2. 사용자가 지정한 작업 브랜치(현재 `feat/destination-place-model`)에서 요청된 범위만 수정하며 필요한 회귀 테스트도 함께 갱신한다.
3. ChatGPT가 **해당 브랜치에 직접 커밋**하고 SHA·수정 내용·검증 증거·남은 점검 사항을 보고한다. 이 승인 범위의 후속 수정/커밋마다 별도의 PATCH 적용이나 반복 승인을 요구하지 않는다.
4. 사용자는 로컬 변경사항을 먼저 점검/보호하고 `git pull --ff-only origin feat/destination-place-model`로 가져와 Jest·빌드·실제 브라우저 화면을 확인한다. 로컬 테스트 명령과 안전장치는 ChatGPT가 제공한다.
5. 사용자가 문제점 또는 만족/승인 의견을 주면 ChatGPT는 로그/스크린샷으로 실제 원인을 구분해 같은 브랜치에 다음 커밋으로 반영한다. 사용자 확인 전에는 브라우저 UX를 완료로 처리하지 않는다.
6. `GitHub 코드 반영`, `로컬 테스트`, `빌드`, `실제 API/DB`, `브라우저 승인`, `배포`를 반드시 구분하여 기록한다. GitHub만 수정했다면 로컬 실행은 NOT_RUN으로 남긴다.
7. 소스에 직접 접근/커밋할 수 없으면 그 제약을 명시한다. 임의의 성공 보고나 테스트 통과 주장은 금지한다.

**금지 및 별도 승인:** `main` 변경/병합, force push, 운영 배포, 승인받지 않은 DB DDL·백필, 사용자 데이터 변경/삭제, 위험한 작업은 이 협업 루프로 자동 승인되지 않는다. 로컬 미커밋 변경은 절대 덮어쓰지 않는다. 홈 V12.3 기존 승인 디자인은 명시된 문제 외 그대로 유지한다.

## Exact Commands

### Run

Frontend:
```powershell
cd frontend
npm start
```

Backend:
```powershell
cd backend
.\gradlew.bat bootRun
```

### Test

Backend:
```powershell
cd backend
.\gradlew.bat test
```

Frontend:
```powershell
cd frontend
npm test -- --watchAll=false
```

### Lint / Format
- 별도 lint/format 스크립트가 정의되어 있지 않으므로 새 도구를 임의로 도입하지 않는다.
- 기본 정적 검사는 `git diff --check`와 기존 빌드/테스트를 사용한다.

### Build

Frontend:
```powershell
cd frontend
npm run build
```

Backend:
```powershell
cd backend
.\gradlew.bat build
```

### Integration / E2E
- Local frontend: `http://localhost:3000`
- Local backend: `http://localhost:8080`
- Local MySQL: `localhost:3306`
- 프론트/백엔드 API 계약이 변경되면 두 서버를 함께 실행해 실제 연동을 확인한다.
- 현재 별도 E2E 프레임워크는 강제하지 않는다.

## Architecture Invariants
- `frontend/`와 `backend/`는 하나의 사용자 기능을 기준으로 함께 변경할 수 있다.
- 프론트 변경만으로 해결되지 않는 요구사항은 백엔드 API/도메인 변경까지 검토한다.
- 임시 하드코딩 또는 fallback으로 서버 데이터 오류를 숨기지 않는다.
- 실제 서버 데이터와 데모 데이터를 사용자에게 구분 없이 혼합하지 않는다.
- 공통 API 계약을 변경하면 호출부와 서버 구현을 같은 작업 범위에서 검증한다.

## Authentication / Authorization
- JWT 기반 인증을 사용한다.
- 인증이 필요한 기능과 공개 조회 기능의 경계를 프론트와 백엔드에서 일치시킨다.
- 인증/인가 변경 시 프론트 route guard와 Spring Security 설정을 함께 확인한다.
- 비밀번호, JWT secret, OAuth secret, 메일 비밀번호 등 secret은 문서나 Git에 기록하지 않는다.

## Database / Migration
- Migration tool: 현재 별도 migration tool을 강제하지 않는다.
- Migration rules:
  - 스키마/도메인 변경 전 기존 데이터와 배포 환경 영향을 확인한다.
  - 운영 데이터의 파괴적 변경은 사용자 명시적 승인 없이 수행하지 않는다.
- Local DB: MySQL 8.4 / `noman_go`
- Test DB: 현재 프로젝트 테스트 설정을 따른다.

## Domain Invariants
- 여행 일정 조회/수정은 사용자 소유권 검증을 유지한다.
- 일정의 `day`, `visitOrder`, 시작 장소, 고정 시간 제약을 훼손하지 않는다.
- 장소 위도/경도가 없을 때 임의 기본 좌표로 정상 데이터처럼 처리하지 않는다.
- 추천, AI, 실시간 등의 사용자 문구는 실제 구현 수준과 일치해야 한다.

## Frontend / UX
- 모바일 우선 UI를 유지한다.
- 핵심 사용자 흐름은 `탐색 → 장소 상세 → 저장 → 일정 생성 → 동선 최적화 → 일정 저장/확인 → 리뷰`를 기준으로 한다.
- Search는 명시적 목적지/장소 검색, Recommend는 테마 기반 발견이라는 역할을 명확히 한다.
- 비활성 또는 미구현 기능을 완성된 기능처럼 노출하지 않는다.
- 사용자의 현재 행동에서 다음 단계가 자연스럽게 이어지도록 한다.
- 기존 접근성과 키보드 조작 수준을 떨어뜨리지 않는다.

## Deployment
- Provider: 현재 기존 프론트/백엔드 배포 환경을 유지한다.
- Build:
  - Frontend: `npm run build`
  - Backend: `./gradlew build`
- Runtime:
  - Frontend/Backend 배포 설정은 각 실제 배포 환경을 따른다.
- Health check:
  - Backend 개발 확인: `/v3/api-docs`
- Production URL: 현재 실제 배포 환경에서 확인하며 문서에 고정값을 하드코딩하지 않는다.
  - 운영 URL은 배포 설정 변경 시 별도로 확인한다.
- Deployment branch:
  - `nomango_fullstack` 자체는 현재 통합 개발/검증 기준으로 사용한다.
- 운영 배포는 별도 승인 작업으로 취급한다.

## CURRENT_STATE Policy
- [x] `docs/CURRENT_STATE.md` 갱신을 주요 작업 완료 조건으로 사용한다.

## Prohibited Changes
- Secret을 Git에 저장하지 않는다.
- `main`에서 직접 기능 개발하지 않는다.
- 테스트/검증 없이 대규모 프론트-백엔드 계약 변경을 완료 처리하지 않는다.
- 사용자 명시적 승인 없이 운영 배포를 수행하지 않는다.
- 사용자 명시적 승인 없이 운영 DB의 파괴적 변경을 수행하지 않는다.
