# SECURITY

다음을 source/Git/chat/log에 직접 남기지 않는다.

- password
- API key
- OAuth secret
- DB password
- JWT secret
- private key
- 운영 access token
- temporary authorization code

환경변수 또는 프로젝트의 secret manager를 사용한다.
secret 존재 확인은 가능하면 `SET / NOT_SET`으로만 확인한다.

인증/인가 방식은 명시적 정책 변경 없이 바꾸지 않는다.

금지 예:

- 403 해결을 위해 permitAll 확대
- CSRF/CORS/security filter 무작정 비활성화
- HttpOnly cookie를 localStorage token으로 임의 전환
- role check 제거
- production security 설정을 local 설정으로 대체

보안 관련 변경은 최소 R2, strategy 자체 변경은 R3 이상으로 간주한다.
