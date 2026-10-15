# CURRENT_STATE.md

> 현재 진행 상태를 다음 세션/다른 AI가 이전 채팅 없이 이어받을 수 있도록 기록한다.
> Secret은 기록하지 않는다.

## Current Task
- Noman-Go 사용자 흐름/UX 개선 착수 전 개발 기반 정리
- AI Development Harness 1.1.1 프로젝트별 초기 설정
- 다음 기능 작업 후보: `feat/user-flow-foundation`

## Current Branch
- `main`
- Harness 초기 설정 커밋 후 기능 브랜치를 생성한다.

## Base Commit
- `3ffc26c74572764d6dbf090e03e6372b64349754`
- Commit: `chore: IDE 설정 파일 제외`

## Completed
- `nomango_fullstack`에 `frontend/`와 `backend/` 통합
- Java 17 실행 환경 확인
- Backend Gradle test 성공
- Frontend `npm ci` 성공
- Local MySQL 8.4 연결 성공
- Backend `localhost:8080` 실행 성공
- Frontend `localhost:3000` 실행 성공
- AI Development Harness 1.1.1 설치 완료

## Important Decisions
- `nomango_fullstack`을 프론트엔드/백엔드 통합 개발 및 검증 기준 저장소로 사용한다.
- Google/Kakao OAuth 연결보다 사용자 흐름과 UX 개선을 우선한다.
- 프론트만으로 해결되지 않는 사용자 요구사항은 백엔드 변경까지 같은 기능 범위에서 검토한다.
- 자세한 결정 근거는 `docs/DECISIONS.md` 참고.

## Changed Files
- Harness installer가 생성한 공통 파일:
  - `AGENTS.md`
  - `.harness-version`
  - `.ai-harness/*`
- 프로젝트별 초기 설정:
  - `docs/PROJECT_RULES.md`
  - `docs/CURRENT_STATE.md`
  - `docs/DECISIONS.md`
  - `scripts/verify.ps1`

## Verification
- Harness 설치 직후 검사:
  - 0 failures
  - 2 warnings: PROJECT_RULES template placeholder, project verification script missing
- Backend:
  - `.\gradlew.bat test` 성공
  - `.\gradlew.bat bootRun` 성공
  - MySQL 연결 및 Tomcat 8080 시작 확인
- Frontend:
  - `npm ci` 성공
  - `npm start` 성공
  - `html2pdf.js` source map warning 1개 존재
- Harness 프로젝트별 설정 완료 후 `check-harness.ps1`를 다시 실행해야 한다.

## Known Issues / Drift
- Header/Footer가 스크롤과 함께 사라진다.
- Home의 추천 목록은 현재 개인화 추천이 아니다.
- Home에 주변 탐색 CTA가 있으나 Search에서 실제 nearby 조회는 아직 지원하지 않는다.
- 일부 AI/실시간 관련 문구가 실제 구현 수준보다 강하다.
- 온보딩과 랜딩의 첫 진입 흐름이 중복된다.
- `/schedule`과 `/my-schedule` 역할이 중복된다.
- 저장 장소에서 일정 생성으로 이어지는 흐름이 약하다.
- 일부 일정 화면에 하드코딩 좌표/fallback 데이터가 남아 있다.
- Frontend에는 오래된 의존성 경고와 audit 취약점이 있으며 별도 유지보수 작업으로 다룬다.

## Remaining Work
- Harness 프로젝트별 설정 패치 적용
- `check-harness.ps1`에서 warning 0개 확인
- Harness 초기 설정 커밋
- `feat/user-flow-foundation` 브랜치 생성
- 사용자 흐름 기반 개선 착수
- 실제 서비스 반영 전 원본 프론트/백엔드 배포 저장소 동기화 절차 확인

## Blockers
- 없음
