# DEBUGGING

문제 발생 시 바로 코드를 바꾸지 않는다.

1. 증상 재현
2. 정확한 error/request/response 확보
3. 로그 확인
4. 관련 코드 확인
5. 설정 확인
6. 배포 revision/artifact 확인
7. 원인 후보 제거
8. root cause 확인
9. 최소 수정
10. regression test
11. broader verification

원칙:

- HTTP status 하나만 보고 원인을 단정하지 않는다.
- 401/403/500을 없애기 위해 security를 약화하지 않는다.
- CORS/OAuth/Cookie/Proxy는 요청이 실제 어디까지 도달했는지 확인한 뒤 수정한다.
- GitHub 최신 코드와 실행 중인 배포 코드를 동일하다고 가정하지 않는다.

보고:

```text
증상:
재현:
확인된 사실:
제외된 원인:
root cause:
미확인:
수정:
검증:
```
