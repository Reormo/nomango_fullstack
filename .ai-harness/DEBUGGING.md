# DEBUGGING

문제 발생 시 바로 코드를 바꾸지 않는다.
검증 도구의 오류도 제품 버그와 동등한 원인 가설로 취급한다.
특히 Windows PowerShell의 UTF-8·한글 응답·JSON 배열·파이프라인 반환 특성을 확인한다.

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
- 원본 HTTP 바이트, Content-Type/charset, JSON 원본 형태, PowerShell 버전을 확인한다.
- `@(Invoke-RestMethod ...)`의 `.Count`만으로 JSON 응답 배열 길이를 단정하지 않는다.
- root cause가 미확정이면 추정이라고 명시하고 불필요한 제품 코드/DB 변경을 보류한다.
- 동일 계열 패치를 반복할 때는 개별 hunk가 아니라 전체 base/source/검증 방식부터 재감사한다.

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
