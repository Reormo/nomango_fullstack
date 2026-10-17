# WORKFLOWS

## Feature

```text
요구사항 → Source of Truth → 영향 범위 → Risk Level → 기존 유사 패턴 → 최소 구현 → targeted test → broader verification → diff review → 문서 → 보고
```

## Refactor

기능 작업과 분리하는 것을 기본으로 한다. 동작 계약을 유지하고 large formatting change와 섞지 않는다.

## API Change

consumer, backward compatibility, request/response, status/error, auth, nullability, field naming, API 문서, frontend 영향을 확인한다.

## Database Change

forward migration, 기존 데이터, nullable/default, FK/index/unique, Entity/Repository/Test 동기화를 확인한다.

## Documentation

이번 변경으로 직접 달라진 계약·구조·운영 방법만 같은 작업에서 갱신한다. 기존 unrelated drift는 CURRENT_STATE/issue/별도 task로 분리한다.

## Reporting

`완료 / 확인 완료 / 미확인 / 남은 작업`을 구분하고 fact와 assumption을 분리한다.
