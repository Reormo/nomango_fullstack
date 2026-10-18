# CORE

## 기본 실행 루프

```text
Inspect → Plan → Implement → Test → Review Diff → Fix → Re-test → Report
```

항상 현재 상태 확인 → 목표/범위 확인 → 정책·코드 확인 → 영향 분석 → 최소 구현 → 검증 → diff → 재검증 → 보고 순서를 기본으로 한다.

## Source of Truth

### 현재 구현 상태

실제 구현 여부는 branch, `git status`, 최근 commit, 실제 source code, 설정, migration, 테스트, CI, 배포 artifact/revision, 실제 서비스 동작에서 확인한다.

문서에 적혀 있다는 이유만으로 구현 완료라고 판단하지 않는다.

### 목표 동작

어떻게 동작해야 하는지는 최신 human-approved 요구사항, User Flow, 정책, ERD, API 명세, 디자인, Architecture, 결정 기록을 기준으로 한다.

코드가 문서와 다르다는 이유만으로 코드가 새로운 정책이라고 판단하지 않는다.

### 충돌

```text
[Source of Truth 충돌]
문서:
현재 코드:
최근 승인 결정:
차이:
이번 작업에서 따라야 할 기준:
```

## 시작 절차

최소:

```bash
git branch --show-current
git status
git log --oneline -5
```

필요하면 `git fetch`.

기본 branch는 프로젝트 규칙 또는 원격 default branch를 확인한다. `main`이라고 임의 가정하지 않는다.

사용자 승인 없이 다음을 실행하지 않는다.

```bash
git reset --hard
git clean -fd
git checkout -- .
git restore .
```

## 요청 해석

구현 전 내부적으로 정리:

```text
목표:
현재 상태:
작업 범위:
제외 범위:
관련 정책:
영향 파일:
Risk Level:
완료 조건:
검증 방법:
```

## 구현 원칙

- 최소 변경
- 기존 패턴 우선
- unrelated refactor 금지
- 필요 없는 dependency 금지
- API 계약 무단 변경 금지
- 요청하지 않은 architecture 재설계 금지

기존 API 수정 시 method/path/request/response/status/error/cookie-header/auth/nullability/field name을 확인한다.

## DB

migration 도구가 정해져 있으면 반드시 해당 방식을 사용한다.
공유/운영 환경에 적용된 migration은 수정하지 않고 새 forward migration을 추가한다.

Entity와 migration의 type/null/default/unique/index/FK/enum/기존 데이터 migration을 함께 확인한다.

## Git

```text
base 최신화 → focused branch → 구현 → 테스트 → diff → 명시적 stage → commit → push → PR → CI/review → merge
```

기본 branch 직접 feature 개발 금지. 가능하면 파일 단위 stage. commit은 논리 단위. 기본 branch force-push 금지.

## 검증

실행 시 `.ai-harness/VALIDATION.md`의 검증 게이트를 따른다.
패치 전체 적용, 셸 종료 코드, Unicode/API JSON 타입을 개별 검증한다.


권장 순서:

1. 정적 확인
2. targeted unit test
3. integration test
4. 전체 test
5. lint/format
6. build/package
7. 실제 실행(필요 시)
8. API/UI/DB 확인
9. `git diff`
10. `git diff --check` 및 `git diff --cached --check`

실행 환경에서 확인하지 못한 것은 '미검증'으로 남긴다. 최종 출력 문자열 대신 단계별 종료 코드/응답/실제 데이터를 증거로 삼는다.

실제 존재하는 명령만 사용한다. CI가 없으면 CI 통과라고 말하지 않는다.
