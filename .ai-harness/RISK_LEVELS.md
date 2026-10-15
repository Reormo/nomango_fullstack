# RISK LEVELS

한 작업에 여러 변경이 있으면 가장 높은 위험 수준을 적용한다.

Risk Level은 변경의 위험도를 분류한다.
PATCH/DIRECT 모드의 원격 변경 승인 규칙이나 프로젝트별 승인 규칙을 대체하지 않는다.

## R0 — Read Only

코드/문서/로그/Git 상태 조회 및 분석. 추가 승인 불필요.

예:

- 파일/로그/설정 읽기
- `git status`, `git log`, `git diff` 조회
- PR/CI/배포 상태 조회
- 원인 분석과 변경 계획 작성

## R1 — Safe Change

작은 내부 로직 수정, 테스트 추가, 문서 수정, 기존 계약을 바꾸지 않는 구현.
명확한 요청 범위 안에서 진행 가능.

예:

- local commit
- focused feature branch push
- PR 생성
- 기존 계약을 유지하는 bug fix
- 문서/테스트 추가

단, 원격 Git 작업은 Risk Level만으로 자동 허용되지 않는다.

- PATCH 모드: GitHub 원격 변경은 사용자가 명시적으로 요청한 경우에만 수행
- DIRECT 모드: feature branch push / PR 생성은 사용자의 현재 요청에 해당 작업이 포함된 경우에만 수행
- default branch 직접 push는 수행하지 않음

## R2 — Contract / Data / History Change

API request/response, DB migration, 인증 흐름, public interface, dependency, schema/index 변경 또는 Git history를 다시 쓰는 작업.

기존 human-approved 정책에서 이미 확정된 변경이면 진행 가능하다.
새 정책 결정이 필요하면 사용자 확인이 필요하다.
영향 범위와 compatibility를 보고한다.

예:

- API 계약 변경
- forward DB migration
- dependency version 변경
- 인증/인가 흐름 변경
- feature branch `--force-with-lease`
- PR merge

PR merge나 원격 history rewrite는 위험 수준과 별개로 사용자의 현재 의도가 명확해야 한다.
DIRECT 모드에서도 이 규칙을 우회하지 않는다.

## R3 — Infrastructure / Architecture / Production Deploy

Docker 도입/제거, CI/CD 구조 변경, cloud/provider, reverse proxy, port/topology, 인증 전략, origin topology, persistent volume 구조 변경, production deployment/rollback.

**명시적 사용자 승인 필요.**

예:

- production deploy
- production rollback
- cloud/provider 변경
- reverse proxy 교체
- database engine 교체
- authentication strategy 변경

실행 전 대상 revision, 영향 범위, rollback/복구 경로를 확인한다.

## R4 — Destructive / Irreversible Production

운영 DB 데이터 삭제, schema drop, volume 삭제, migration history 강제 조작, 기본 branch force push, secret rotation, 비가역 운영 변경.

**반드시 명시적 사용자 승인.** 실행 전 대상·영향·복구 계획을 확인한다.

예:

- default branch force push
- production DB/volume 삭제
- irreversible production data migration
- migration history 강제 수정
- credential/secret rotation

## Quick Reference

| Action | Default Risk |
| --- | --- |
| Read/analyze repository state | R0 |
| Local commit | R1 |
| Push focused feature branch | R1 |
| Open PR | R1 |
| API/schema/auth contract change | R2 |
| Feature branch `--force-with-lease` | R2 |
| Merge PR | R2 |
| Production deploy / rollback | R3 |
| Infrastructure / architecture change | R3 |
| Default branch force push | R4 |
| Production DB / volume deletion | R4 |

프로젝트별 규칙이 더 엄격하면 프로젝트 규칙을 따른다.
