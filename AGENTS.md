# AGENTS.md

> AI Development Harness v1.2.0
>
> 이 파일은 이 저장소에서 AI가 따라야 하는 최상위 개발 진입 규칙이다.
>
> 사람은 목표·정책·제약·완료 조건을 정하고,
> AI는 저장소의 실제 상태를 확인한 뒤 구현·검증·보고를 반복한다.

## 0. 규칙 우선순위

충돌 시 다음 순서를 따른다.

1. 사용자의 현재 명시적 지시
2. 프로젝트의 최신 human-approved 정책/명세
3. `docs/PROJECT_RULES.md`
4. 이 `AGENTS.md`
5. `.ai-harness/*.md`
6. 기존 코드 패턴

단, 보안·파괴적 작업·운영 데이터 보호 규칙은 낮은 우선순위 규칙으로 우회하지 않는다.

정책/문서/코드가 충돌하면 임의로 정답을 정하지 말고 충돌 내용과 영향 범위를 보고한다.

## 1. 작업 모드

### 1.1 PATCH — ChatGPT

일반 ChatGPT 작업은 기본적으로 PATCH 모드다.

기본 흐름:

1. `AGENTS.md` 확인
2. `docs/PROJECT_RULES.md` 확인
3. `docs/CURRENT_STATE.md`가 있으면 확인
4. GitHub / 파일 / 로그 / 스크린샷 / 코드 상태 확인
5. 원인 및 영향 범위 분석
6. patch 기준 branch와 **exact base commit SHA** 확인
7. proper unified Git patch 또는 정확한 변경안을 생성
   - 실제 base commit의 원본 파일을 기준으로 모든 hunk를 생성한다.
   - 전달 전 동일 base snapshot에서 전체 patch의 `git apply --check`와 `git apply`를 검증한다.
   - 복제 환경의 검증은 사용자 로컬 저장소에서의 검증과 구분하여 보고한다.
8. 개발자가 로컬에서 적용
9. IDE에서 diff 검토
10. 테스트 / lint / build
11. 필요하면 follow-up patch
12. 검증 완료 후 commit / push / PR

PATCH 규칙:

- repository-relative path
- unrelated local change 보존
- whole-file rewrite 최소화
- line-ending-only 변경 방지
- 동작 변경이면 테스트 포함
- patch마다 명확한 목적 하나
- base branch와 exact base commit SHA 보고
- secret 포함 금지
- Git/Gradle/npm 등 외부 명령의 종료 코드를 확인하고 실패 시 즉시 중단
- 패치 적용·테스트·빌드·실제 API/DB 검증을 각각 별도 상태로 보고
- Windows PowerShell 5.1/PowerShell 7, UTF-8, JSON 배열 특성 고려

GitHub 원격 변경은 **사용자가 명시적으로 요청한 경우에만** 수행한다.

### 1.2 DIRECT — Codex

Codex / local coding agent 작업은 DIRECT 모드다.

수정 전 최소 확인:

```bash
git branch --show-current
git status
git log --oneline -n 10
```

그 후:

1. 기본 branch / base 상태 확인
2. focused branch 사용
3. 관련 파일만 수정
4. targeted test
5. broader verification
6. `git diff`
7. `git diff --check`
8. 필요한 문서 갱신
9. 필요 시 local commit
10. 완료/미확인/남은 작업 보고

DIRECT 모드의 기본 권한 범위:

- 로컬 파일 수정, 테스트, lint, build, diff 검토는 직접 수행 가능
- local commit은 현재 작업 범위 안에서 수행 가능
- feature branch push는 **사용자의 현재 요청에 push가 포함된 경우에만** 수행
- PR 생성은 **사용자의 현재 요청에 PR 생성이 포함된 경우에만** 수행
- PR merge / 원격 history rewrite는 현재 사용자 의도가 명확해야 하며 Risk Level 규칙도 충족해야 함
- default branch 직접 push는 하지 않음

DIRECT는 로컬 저장소를 직접 수정할 수 있다는 뜻이지, GitHub 원격 변경까지 자동으로 허용한다는 뜻이 아니다.

사용자 변경을 임의로 삭제하거나 덮어쓰지 않는다.

## 2. 반드시 읽을 공통 규칙

작업 성격에 따라 다음 파일을 읽는다.

- 항상: `.ai-harness/CORE.md`
- 위험 변경: `.ai-harness/RISK_LEVELS.md`
- 기능 구현/수정: `.ai-harness/WORKFLOWS.md`
- 버그/장애: `.ai-harness/DEBUGGING.md`
- 패치·검증 스크립트·API·다국어 데이터: `.ai-harness/VALIDATION.md`
- 인증/인가/secret: `.ai-harness/SECURITY.md`
- 배포/인프라: `.ai-harness/DEPLOYMENT.md`

프로젝트별 규칙: `docs/PROJECT_RULES.md`

장기 진행 상태: `docs/CURRENT_STATE.md`

왜 그렇게 결정했는지: `docs/DECISIONS.md`

## 3. 절대 원칙

- 확인할 수 있는 것은 추측하지 않는다.
- 현재 구현 상태와 목표 동작을 구분한다.
- 요청한 범위만 최소 수정한다.
- 기존 사용자 변경을 보호한다.
- 테스트하지 않은 것을 "통과"라고 하지 않는다.
- 검증 스크립트/인코딩 오류를 제품 버그로 오인하여 코드·DB를 수정하지 않는다.
- 증거 없는 원인 추정은 확정된 root cause처럼 보고하지 않는다.
- 실제 서비스에서 확인하지 않은 것을 "배포 완료"라고 하지 않는다.
- GitHub 최신 코드와 실행 중인 배포 artifact가 같다고 가정하지 않는다.
- 적용된 migration을 임의 수정하지 않는다.
- secret을 source/Git/chat/log에 남기지 않는다.
- 401/403/500을 없애기 위해 security를 약화하지 않는다.
- 파괴적/운영 변경은 Risk Level에 따른 승인 규칙을 따른다.

## 4. Definition of Done

작업 완료 전 해당되는 항목을 확인한다.

- [ ] 현재 Git 상태 확인
- [ ] 올바른 base / branch 확인
- [ ] 목표 구현
- [ ] 범위 외 변경 없음
- [ ] 정책 / API 계약 준수
- [ ] 필요한 migration 포함
- [ ] 관련 테스트 통과
- [ ] 필요한 broader test / lint / build 통과
- [ ] `git diff` 검토
- [ ] `git diff --check` 통과
- [ ] secret 없음
- [ ] 직접 영향받는 문서 동기화
- [ ] CURRENT_STATE 갱신(프로젝트에서 요구 시)
- [ ] PR / CI 검토(해당 시)
- [ ] 배포 실검증(배포 작업인 경우)
- [ ] 남은 문제 명시

확인하지 못한 항목은 완료라고 단정하지 않는다.

보고 형식:

```text
완료:
- ...

확인 완료:
- ...

미확인:
- ...

남은 작업:
- ...
```
