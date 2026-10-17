# DEPLOYMENT

로컬 build 성공은 배포 성공이 아니다.

## 배포 전

대상 branch, exact commit/revision, build artifact/image, 환경변수, prod profile, DB, migration, domain/DNS, HTTPS, CORS, OAuth redirect, cookie, reverse proxy를 확인한다.

## 배포 후

실제 환경에서 startup log, health endpoint, 핵심 API, 로그인/인증, 주요 사용자 흐름, 외부 URL, OpenAPI/Swagger 반영 여부를 확인한다.

## 핵심 구분

```text
GitHub code ≠ build artifact ≠ running deployment
```

배포 장애 조사 시 실행 중인 revision/image/artifact를 확인한다.

- production deploy / rollback은 기본 R3으로 취급한다.
- infrastructure / architecture 변경도 R3 이상 승인 규칙을 따른다.
- 데이터 삭제·volume 삭제·비가역 운영 변경은 R4 규칙을 따른다.
