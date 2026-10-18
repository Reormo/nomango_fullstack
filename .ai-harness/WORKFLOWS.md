# WORKFLOWS

## Feature

```text
요구사항 → Source of Truth → 영향 범위 → Risk Level → 기존 유사 패턴 → 최소 구현 → targeted test → broader verification → diff review → 문서 → 보고
```

## Refactor

기능 작업과 분리하는 것을 기본으로 한다. 동작 계약을 유지하고 large formatting change와 섞지 않는다.

## Patch / Validation Gate

`.ai-harness/VALIDATION.md`의 사전 검증 게이트를 통과해야 패치를 전달한다.
실제 base 파일에 전체 패치를 적용할 수 있는지 확인하고, 대상 사용자 로컬 환경은 별도 검증 대상으로 둔다.
다국어·Windows·PowerShell·JSON 배열/객체를 다루는 작업은 회귀 검증 케이스를 포함한다.

## API Change

consumer, backward compatibility, request/response, status/error, auth, nullability, field naming, API 문서, frontend 영향을 확인한다.

## Database Change

forward migration, 기존 데이터, nullable/default, FK/index/unique, Entity/Repository/Test 동기화를 확인한다.

## Documentation

이번 변경으로 직접 달라진 계약·구조·운영 방법만 같은 작업에서 갱신한다. 기존 unrelated drift는 CURRENT_STATE/issue/별도 task로 분리한다.

## Failure Triage

실패가 발생하면 제품 코드, 데이터, 배포 버전, 인프라, 검증 도구를 각각 후보로 점검한다.
검증 도구의 버그라면 검증 도구만 수정하고 정상 제품 코드/DB를 손대지 않는다.
검증 명령이 실제로 안전하게 실패하는지도 확인한다.

## Reporting

`완료 / 확인 완료 / 미확인 / 남은 작업`을 구분하고 fact와 assumption을 분리한다.
