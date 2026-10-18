# Noman-Go Backend API 명세서

> 기준: `feat/user-flow-foundation` 브랜치의 Controller, DTO, SecurityConfig,
> GlobalExceptionHandler 및 직접 연결된 Service 구현
>
> 최종 확인일: 2026-10-18
> 이 문서는 희망 설계가 아니라 현재 구현된 요청·응답 계약을 설명한다.

## 1. 공통 사항

### 1.1 기본 정보

| 항목 | 값 |
|---|---|
| 로컬 Base URL | `http://localhost:8080` |
| 현재 배포 Base URL | `http://3.27.110.86:8080` |
| 기본 요청 형식 | `application/json` |
| 인증 방식 | JWT Bearer Token |
| Swagger UI | `/swagger-ui/index.html` |
| OpenAPI JSON | `/v3/api-docs` |

보호된 API 요청에는 로그인 또는 소셜 로그인으로 받은 Noman-Go JWT를 전송한다.

```http
Authorization: Bearer <NOMAN_GO_JWT>
```

JWT subject는 현재 사용자 이메일이다. 서버는 JWT 검증 후 DB에 사용자가
존재하는 경우에만 인증 정보를 구성한다.

### 1.2 권한 표기

| 표기 | 설명 |
|---|---|
| 공개 | JWT 없이 호출 가능 |
| 사용자 | 유효한 JWT 필요 (`USER`, `ADMIN`) |
| 관리자 | 유효한 JWT와 `ADMIN` 역할 필요 |

공개 경로는 `/api/auth/**`, `/api/email/**`, Swagger/OpenAPI 경로뿐이다.
나머지는 컨트롤러에 별도 권한 애너테이션이 없어도 `SecurityConfig`에 의해
인증이 필요하다.

서블릿 컨테이너가 내부 오류를 처리할 때 사용하는 `DispatcherType.ERROR`는
별도로 허용한다. 이는 일반 요청이나 보호 API를 공개하는 규칙이 아니라, 원래
발생한 서버 오류가 `/error` 처리 중 인증 `403`으로 바뀌는 것을 방지하는 규칙이다.
클라이언트가 직접 보내는 일반 `REQUEST /error`는 이 규칙에 해당하지 않는다.

### 1.3 공통 상태 코드와 오류

| 상태 | 의미 | 현재 응답 형식 |
|---|---|---|
| `200 OK` | 대부분의 조회·생성·수정·삭제 성공 | 엔드포인트별 JSON 또는 문자열 |
| `204 No Content` | 최근 검색어 삭제 성공 | 본문 없음 |
| `400 Bad Request` | `IllegalArgumentException`, 이메일 인증 실패 등 | 대체로 `{"message":"오류 메시지"}` |
| `403 Forbidden` | JWT 누락/무효, 역할 부족, 일부 소유권 위반 | 발생 위치에 따라 본문 형식이 다를 수 있음 |
| `503 Service Unavailable` | Google OAuth 필수 실행 설정 누락 | `{"message":"소셜 로그인 서비스 설정이 완료되지 않았습니다."}` |
| `500 Internal Server Error` | 별도 처리되지 않은 예외 | Spring Boot 기본 오류 응답 |

`IllegalArgumentException`과 서비스 계층의 `AccessDeniedException`은 다음처럼
처리된다.

```json
{
  "message": "오류 메시지"
}
```

주의:

- 인증이 없거나 JWT가 유효하지 않은 보호 API는 현재 `401`이 아니라 `403`을 반환한다.
- 내부 오류의 ERROR 디스패치는 인증 `403`으로 덮어쓰지 않는다. 그렇다고 원래
  내부 오류가 성공 응답으로 바뀌는 것은 아니다.
- Google OAuth 설정 예외의 내부 메시지와 스택 추적은 클라이언트 응답에 포함하지
  않는다. 서버 로그에는 진단용 예외가 기록된다.
- 잘못된 이메일 인증번호는 위 JSON과 달리 `400`과 문자열 본문을 반환한다.
- `NoSuchElementException`, DB 제약 오류 등에는 공통 오류 형식이 보장되지 않는다.
- 요청 DTO에 Bean Validation 애너테이션과 `@Valid`가 없다. 아래 제약 중 다수는
  서비스에서 검사된다.

### 1.4 날짜·시간 형식

| Java 타입 | JSON 예시 |
|---|---|
| `LocalDate` | `"2026-09-26"` |
| `LocalTime` | `"10:30:00"` 또는 `"10:30"` |
| `LocalDateTime` | `"2026-09-26T10:30:00"` |

`startTime` 쿼리 파라미터는 `HH:mm` 형식이다. 응답의 `LocalTime`은 값에 따라
초가 생략될 수 있다.

## 2. 엔드포인트 요약

### 2.1 인증 및 이메일

| Method | Path | 권한 | 설명 |
|---|---|---|---|
| `POST` | `/api/auth/signup` | 공개 | 로컬 회원가입 |
| `POST` | `/api/auth/login` | 공개 | 로컬 로그인 및 JWT 발급 |
| `GET` | `/api/auth/kakao/authorize` | 공개 | 카카오 인가 URL과 state 발급 |
| `POST` | `/api/auth/kakao/login` | 공개 | 카카오 인가 코드 로그인 |
| `GET` | `/api/auth/google/authorize` | 공개 | Google 인가 URL과 state 발급 |
| `POST` | `/api/auth/google/login` | 공개 | Google 인가 코드 로그인 |
| `POST` | `/api/email/send` | 공개 | 이메일 인증번호 발송 |
| `POST` | `/api/email/verify` | 공개 | 이메일 인증번호 검증 |

### 2.2 여행 및 일정

| Method | Path | 권한 | 설명 |
|---|---|---|---|
| `POST` | `/api/trips` | 사용자 | 여행 생성 |
| `GET` | `/api/trips` | 사용자 | 내 여행 목록 조회 |
| `GET` | `/api/trips/{id}` | 사용자/소유자 | 여행 단건 조회 |
| `PUT` | `/api/trips/{id}` | 사용자/소유자 | 여행 전체 수정 |
| `DELETE` | `/api/trips/{id}` | 사용자/소유자 | 여행 삭제 |
| `POST` | `/api/trips/{tripId}/places/{placeId}` | 사용자/소유자 | 여행에 장소 추가 |
| `GET` | `/api/trips/{tripId}/places` | 사용자/소유자 | 여행의 전체 장소 조회 |
| `GET` | `/api/trips/{tripId}/days/{day}/places` | 사용자/소유자 | 특정 일차 장소 조회 |
| `POST` | `/api/trips/{tripId}/days/{day}/places/{tripPlaceId}/start` | 사용자/소유자 | 시작 장소 지정 |
| `PATCH` | `/api/trips/{tripId}/days/{day}/places/{tripPlaceId}/schedule` | 사용자/소유자 | 장소 일정 설정 |
| `PATCH` | `/api/trips/{tripId}/days/{day}/places/{tripPlaceId}/memo` | 사용자/소유자 | 장소 메모 수정 |
| `PATCH` | `/api/trips/{tripId}/days/{day}/places/order` | 사용자/소유자 | 변경한 방문 순서 저장 및 시간 재계산 |
| `POST` | `/api/trips/{tripId}/days/{day}/optimize` | 사용자/소유자 | 방문 순서 최적화 |
| `GET` | `/api/trips/{tripId}/days/{day}/timeline` | 사용자/소유자 | 타임라인 계산 |

### 2.3 장소, 추천, 검색 기록

| Method | Path | 권한 | 설명 |
|---|---|---|---|
| `POST` | `/api/places` | 관리자 | 장소 등록 |
| `GET` | `/api/places` | 사용자 | 전체 장소 조회 |
| `GET` | `/api/places/search` | 사용자 | 장소 검색 및 최근 검색어 기록 |
| `GET` | `/api/places/{id}` | 사용자 | 장소 단건 조회 |
| `DELETE` | `/api/places/{id}` | 관리자 | 장소 삭제 |
| `GET` | `/api/recommendations` | 사용자 | 지역/테마별 장소 추천 조회 |
| `GET` | `/api/recent-searches` | 사용자 | 최근 검색어 조회 |
| `DELETE` | `/api/recent-searches/{id}` | 사용자/소유자 | 최근 검색어 단건 삭제 |
| `DELETE` | `/api/recent-searches` | 사용자 | 최근 검색어 전체 삭제 |
| `GET` | `/api/recent-places` | 사용자 | 최근 본 장소 조회 |

### 2.4 폴더, 리뷰, 문의, 마이페이지

| Method | Path | 권한 | 설명 |
|---|---|---|---|
| `POST` | `/api/folders` | 사용자 | 폴더 생성 |
| `GET` | `/api/folders` | 사용자 | 내 폴더 조회 |
| `POST` | `/api/folders/{folderId}/places/{placeId}` | 사용자/폴더 소유자 | 폴더에 장소 저장 |
| `DELETE` | `/api/folders/{folderId}/places/{placeId}` | 사용자/폴더 소유자 | 폴더에서 장소 삭제 |
| `GET` | `/api/folders/{folderId}/places` | 사용자/폴더 소유자 | 폴더의 장소 조회 |
| `POST` | `/api/places/{placeId}/reviews` | 사용자 | 리뷰 작성 |
| `GET` | `/api/places/{placeId}/reviews` | 사용자 | 장소 리뷰 조회 |
| `POST` | `/api/inquiries` | 사용자 | 문의 등록 |
| `GET` | `/api/inquiries` | 사용자 | 내 문의 조회 |
| `GET` | `/api/inquiries/admin` | 관리자 | 전체 문의 조회 |
| `POST` | `/api/inquiries/admin/{id}/answer` | 관리자 | 문의 답변 등록 |
| `GET` | `/api/mypage/stats` | 사용자 | 내 활동 통계 조회 |

## 3. 인증 및 이메일 API

### 3.1 로컬 회원가입

`POST /api/auth/signup` — 공개

```json
{
  "email": "user@example.com",
  "password": "Password!1",
  "nickname": "노망고"
}
```

| 필드 | 타입 | 필수 | 제약/설명 |
|---|---|---|---|
| `email` | string | O | 먼저 이메일 인증 완료. trim 및 소문자 정규화 |
| `password` | string | O | 10자 이상, 영문 대문자·소문자·특수문자 `@$!%*?&#~` 포함 |
| `nickname` | string | 사실상 O | DB에서 null 불가, 컨트롤러 별도 검증 없음 |

성공: `200 OK`, 문자열 `회원가입이 완료되었습니다.`

주요 `400`: 이메일 미인증, 이메일 중복, 비밀번호 규칙 위반, 이메일 누락.

### 3.2 로컬 로그인

`POST /api/auth/login` — 공개

```json
{
  "email": "user@example.com",
  "password": "Password!1"
}
```

성공: `200 OK`, **JSON 객체가 아닌 JWT 원문 문자열**

```text
eyJhbGciOiJIUzI1NiJ9...
```

주요 `400`: 가입되지 않은 이메일, 비밀번호 불일치, 소셜 계정으로 로컬 로그인 시도.

### 3.3 카카오/Google 인가 정보 발급

- `GET /api/auth/kakao/authorize`
- `GET /api/auth/google/authorize`

모두 공개이며 응답 구조가 같다.

```json
{
  "authorizationUrl": "https://provider.example/authorize?...",
  "state": "single-use-state"
}
```

`state`는 짧은 유효기간을 가진 일회용 값이다. 콜백에서 받은 `state`와 `code`를
함께 로그인 API에 전달한다.

Google 인가 정보 발급의 정상 응답은 `200 OK`다. 이 요청은 공개 API이므로
`Authorization` 헤더가 필요하지 않다. 실행 중인 백엔드에 nonblank
`GOOGLE_CLIENT_ID`와 `GOOGLE_REDIRECT_URI`가 적용되어 있어야 한다.

Google 필수 설정이 누락된 경우 빈 `403` 대신 다음 응답을 반환한다.

```http
HTTP/1.1 503 Service Unavailable
Content-Type: application/json
```

```json
{
  "message": "소셜 로그인 서비스 설정이 완료되지 않았습니다."
}
```

이 응답에는 client ID, redirect URI 실제 값, 비밀키, 스택 추적이 포함되지 않는다.
카카오 설정 누락 오류는 현재 이 전용 `503` 처리 대상이 아니다.

### 3.4 카카오/Google 소셜 로그인

- `POST /api/auth/kakao/login`
- `POST /api/auth/google/login`

```json
{
  "code": "provider-authorization-code",
  "state": "single-use-state"
}
```

응답: `200 OK`

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "newUser": true
}
```

주요 `400`: 요청/state/code 누락, 만료 또는 재사용된 state, provider가 맞지 않는
state, 동일 이메일의 기존 계정 충돌.

### 3.5 이메일 인증번호 발송

`POST /api/email/send` — 공개

```json
{
  "email": "user@example.com"
}
```

성공: `200 OK`, `인증번호가 이메일로 발송되었습니다.`

- 인증번호는 6자리이며 5분간 유효하다.
- 재발송 대기시간은 60초다.
- 이메일은 trim 및 소문자 정규화된다.

### 3.6 이메일 인증번호 검증

`POST /api/email/verify` — 공개

```json
{
  "email": "user@example.com",
  "code": "123456"
}
```

| 결과 | 상태 | 본문 |
|---|---|---|
| 일치 | `200` | `인증 성공!` |
| 불일치 | `400` | `인증번호가 틀렸습니다.` |
| 만료/시도 횟수 초과 | `400` | `{"message":"..."}` |

인증 성공 상태는 10분간 유효하고 회원가입 성공 시 소비된다. 실패는 최대 5회다.

## 4. 여행 API

### 4.1 여행 생성

`POST /api/trips` — 사용자

```json
{
  "title": "제주도 3박 4일",
  "destination": "제주도",
  "startDate": "2026-10-03",
  "endDate": "2026-10-06",
  "latitude": 33.4996,
  "longitude": 126.5312
}
```

성공: `200 OK`, `TripResponse`

```json
{
  "id": 1,
  "title": "제주도 3박 4일",
  "destination": "제주도",
  "startDate": "2026-10-03",
  "endDate": "2026-10-06",
  "mapType": "KAKAO",
  "routeUrl": "https://..."
}
```

`mapType`은 국내 좌표면 `KAKAO`, 해외 좌표면 `GOOGLE`이다. `routeUrl`은 외부
지도 길찾기 링크다.

### 4.2 내 여행 목록 조회

`GET /api/trips` — 사용자

성공: `200 OK`, `TripResponse[]`. 인증 사용자 소유 여행만 반환한다.

### 4.3 여행 단건 조회

`GET /api/trips/{id}` — 사용자/소유자

성공: `200 OK`, `TripResponse`.

### 4.4 여행 수정

`PUT /api/trips/{id}` — 사용자/소유자

요청은 여행 생성과 같은 `TripRequest` 전체 필드를 사용한다. 성공 시 `200 OK`와
수정된 `TripResponse`를 반환한다.

### 4.5 여행 삭제

`DELETE /api/trips/{id}` — 사용자/소유자

성공: `200 OK`, `여행 일정이 성공적으로 삭제되었습니다.`

현재 여행 단건 조회/수정/삭제의 소유권 위반은 서비스 구현상 `403`이 아니라
`400`으로 처리된다.

## 5. 여행 장소 및 일정 API

### 5.1 여행에 장소 추가

`POST /api/trips/{tripId}/places/{placeId}?day=1&visitOrder=1`

권한: 사용자/여행 소유자

| 값 | 위치 | 타입 | 필수 | 제약 |
|---|---|---|---|---|
| `tripId` | path | long | O | 소유한 여행 ID |
| `placeId` | path | long | O | 존재하는 장소 ID |
| `day` | query | int | O | 1 이상, 여행 기간 안의 일차 |
| `visitOrder` | query | int | O | 1 이상 |

성공: `200 OK`, `TripPlaceResponse`.

### 5.2 여행 장소 조회

- `GET /api/trips/{tripId}/places`: 전체 일차, day/visitOrder 오름차순
- `GET /api/trips/{tripId}/days/{day}/places`: 특정 일차, visitOrder 오름차순

권한: 사용자/여행 소유자. 성공: `200 OK`, `TripPlaceResponse[]`.

### 5.3 시작 장소 지정

`POST /api/trips/{tripId}/days/{day}/places/{tripPlaceId}/start`

선택 장소를 해당 일차의 첫 장소로 이동하고 방문 순서를 1부터 다시 부여한다.
고정 시간 장소는 시작 장소로 지정할 수 없다.

권한: 사용자/여행 소유자. 성공: `200 OK`, 지정된 `TripPlaceResponse`.

### 5.4 장소 일정 수정

`PATCH /api/trips/{tripId}/days/{day}/places/{tripPlaceId}/schedule`

```json
{
  "fixed": true,
  "arrivalTime": "14:30:00",
  "stayDuration": 90,
  "isNextDay": false
}
```

| 필드 | 타입 | 필수 | 설명 |
|---|---|---|---|
| `fixed` | boolean | X | 고정 시간 장소 여부 |
| `arrivalTime` | string (`LocalTime`) | 조건부 | `fixed=true`이면 필수 |
| `stayDuration` | integer | X | 체류 시간(분), 1~1440 |
| `isNextDay` | boolean | X | 고정 시간이 기준 일차의 다음 날인지 여부 |

부분 수정이다. 시작 장소는 고정 장소로 바꿀 수 없고, `isNextDay=true`는 고정
장소에만 허용된다. 권한: 사용자/여행 소유자. 성공: `200 OK`, 수정된
`TripPlaceResponse`.

### 5.5 장소 메모 수정

`PATCH /api/trips/{tripId}/days/{day}/places/{tripPlaceId}/memo`

```json
{
  "memo": "입장권 사전 예매"
}
```

`memo`는 null일 수 있으며 값이 있으면 최대 500자다. 권한: 사용자/여행 소유자.
성공: `200 OK`, 수정된 `TripPlaceResponse`.

### 5.6 방문 순서 저장 및 시간 재계산

`PATCH /api/trips/{tripId}/days/{day}/places/order`

```json
{
  "tripPlaceIds": [15, 8, 21, 4],
  "startTime": "10:00"
}
```

| 필드 | 타입 | 필수 | 설명 |
|---|---|---|---|
| `tripPlaceIds` | long[] | O | 저장할 방문 순서대로 나열한 해당 일차의 TripPlace ID |
| `startTime` | string | O | 시간 재계산 기준 시작 시각 (`HH:mm`) |

권한: 사용자/여행 소유자. 성공: `200 OK`, 저장된 순서의
`TripPlaceResponse[]`.

- 해당 일차의 모든 TripPlace ID를 빠짐없이, 중복 없이 정확히 한 번씩 보내야 한다.
- 시작 장소가 지정되어 있다면 반드시 첫 번째여야 한다.
- 저장 시 `visitOrder`를 1부터 다시 부여한다.
- `startTime`, 장소 간 이동 시간, 체류 시간, 고정 방문 시간을 반영해
  `arrivalTime`과 `departureTime`을 다시 계산한다.
- 고정 방문 시간까지 도착할 수 없는 순서는 `400`으로 거절되며 변경 사항은
  트랜잭션에서 롤백된다.
- 저장 후 `GET /api/trips/{tripId}/days/{day}/places`를 다시 호출하면 새로고침이나
  재접속 후에도 저장된 순서를 복원할 수 있다.

### 5.7 방문 순서 최적화

`POST /api/trips/{tripId}/days/{day}/optimize?startTime=10:00`

| 파라미터 | 필수 | 기본값 | 설명 |
|---|---|---|---|
| `startTime` | X | `10:00` | 일정 시작 시각 (`HH:mm`) |

권한: 사용자/여행 소유자. 성공: `200 OK`, 최적화된 `TripPlaceResponse[]`.

- 시작 장소가 있으면 가장 먼저 배치한다.
- 고정 시간 장소의 도착 가능 여부를 고려한다.
- 나머지는 Haversine 거리와 시속 40km 가정으로 계산한다.
- 시작 장소가 없으면 여행 시작 좌표에서 첫 장소까지 이동 시간을 포함한다.
- 빈 일차는 빈 배열을 반환한다.

### 5.8 타임라인 조회

`GET /api/trips/{tripId}/days/{day}/timeline?startTime=10:00`

`startTime`은 필수이며 `HH:mm` 형식이다. 권한: 사용자/여행 소유자.

성공: `200 OK`, `TimelineResponse[]`.

```json
[
  {
    "visitOrder": 1,
    "placeName": "성산일출봉",
    "placeCategory": "LANDMARK",
    "placeCategoryLabel": "명소",
    "arrivalTime": "10:25",
    "departureTime": "11:25",
    "arrivalDateTime": "2026-10-03T10:25",
    "departureDateTime": "2026-10-03T11:25",
    "arrivalDayOffset": 0,
    "departureDayOffset": 0,
    "stayMinutes": 60,
    "travelMinutesFromPrevious": 25
  }
]
```

day offset은 해당 여행 일차 기준 날짜로부터 지난 날짜 수다. 자정을 넘으면 1
이상이 된다. 빈 일차는 빈 배열을 반환한다.

### 5.9 TripPlaceResponse

```json
{
  "id": 10,
  "tripId": 1,
  "placeId": 25,
  "placeName": "성산일출봉",
  "latitude": 33.4581,
  "longitude": 126.9425,
  "address": "제주특별자치도 서귀포시",
  "placeCategory": "LANDMARK",
  "placeCategoryLabel": "명소",
  "day": 1,
  "visitOrder": 1,
  "isStartPoint": false,
  "arrivalTime": "10:25:00",
  "departureTime": "11:25:00",
  "stayDuration": 60,
  "isFixed": false,
  "isNextDay": false,
  "memo": null
}
```

## 6. 장소 및 추천 API

### 6.1 장소 등록

`POST /api/places` — 관리자

요청은 JPA `Place` 엔티티로 역직렬화하며 응답은 `PlaceResponse`를 사용한다.

```json
{
  "region": "제주",
  "name": "성산일출봉",
  "theme": "자연",
  "description": "설명",
  "address": "제주특별자치도 서귀포시",
  "latitude": 33.4581,
  "longitude": 126.9425,
  "placeCategory": "LANDMARK"
}
```

성공: `200 OK`, 생성된 `PlaceResponse`. `id`는 DB에서 생성된다.

### 6.2 전체 장소 조회

`GET /api/places` — 사용자

성공: `200 OK`, `PlaceResponse[]`.

### 6.3 장소 검색

`GET /api/places/search?keyword=제주` — 사용자

`keyword`는 필수다. trim 후 빈 값은 허용하지 않고, 연속 공백을 정규화하며,
최대 100자다.

성공: `200 OK`, `PlaceResponse[]`. 검색어는 최근 검색어로 기록된다. 대소문자를
무시해 같은 검색어는 최신 시각으로 갱신하며 최신 10개만 유지한다.

### 6.4 장소 단건 조회

`GET /api/places/{id}` — 사용자

성공: `200 OK`, `PlaceResponse`. 존재하지 않으면 `400`이다. 현재 이 API 자체는 최근 본
장소를 기록하지 않는다.

### 6.5 장소 삭제

`DELETE /api/places/{id}` — 관리자

성공: `200 OK`, `장소 삭제 완료`.

### 6.6 장소 추천 조회

`GET /api/recommendations?region=제주&theme=자연` — 사용자

`region`, `theme`은 모두 선택이다. 둘 다 있으면 AND, 하나만 있으면 해당 조건,
둘 다 없으면 전체 장소를 반환한다. 두 필터는 완전 일치다. 응답은 `Place[]`다.

### 6.7 PlaceResponse 및 장소 카테고리

`/api/places`, `/api/places/search`, `/api/places/{id}`, `/api/recent-places`,
`/api/folders/{folderId}/places`의 장소 응답은 `PlaceResponse` 계약을 사용한다.

| 필드 | 타입 | 설명 |
|---|---|---|
| `id` | long | 장소 ID |
| `region` | string | 지역 |
| `name` | string | 장소명 |
| `theme` | string | 테마 |
| `description` | string | 설명 |
| `address` | string | 주소 |
| `latitude` | number | 위도 |
| `longitude` | number | 경도 |
| `placeCategory` | string | 장소 카테고리 enum 이름 |
| `placeCategoryLabel` | string | 사용자 표시용 한국어 카테고리 |

`placeCategory`는 `LANDMARK`, `CULTURE`, `NATURE`, `FOOD`, `SHOPPING`,
`EXPERIENCE`, `STAY` 중 하나다. `placeCategoryLabel`은 각각 `명소`, `문화`,
`자연`, `맛집`, `쇼핑`, `체험`, `숙박`으로 내려간다.

`POST /api/places` 요청에서 `placeCategory`를 생략하면 서버가 장소명·테마·설명
등을 기준으로 카테고리를 분류해 저장한다. `theme`은 별도 enum으로 제한하지 않는다.

`GET /api/recommendations`는 현재 JPA `Place[]`를 직접 반환한다. 이 응답에도
저장된 `placeCategory`는 포함되지만 `placeCategoryLabel`은 포함되지 않는다.

### 6.8 Destination 조회 API

여행지는 개별 `Place`와 구분하며, URL에는 DB 정수 ID 대신 안정적인 `code`를 쓴다.
세 API 모두 **공개 GET**이며 인증 토큰이 없어도 조회할 수 있다.

- `GET /api/destinations` — 여행지 목록 (`name` 오름차순)
- `GET /api/destinations/{code}` — 여행지 단건 (예: `tokyo`)
- `GET /api/destinations/{code}/places` — 해당 여행지에 속한 장소 목록 (`name` 오름차순)

여행지 DTO 예시:

```json
{
  "id": 1,
  "code": "tokyo",
  "name": "도쿄",
  "countryCode": "JP",
  "countryName": "일본",
  "scope": "OVERSEAS"
}
```

`scope`는 `DOMESTIC` 또는 `OVERSEAS`다. 목록/소속 장소 응답은 배열이며,
소속 장소는 기존 `PlaceResponse` DTO와 같은 필드를 사용한다.
등록되지 않은 `code`는 `404 Not Found`다.

`POST /api/places`는 기존 `region` 필드를 계속 받지만, 서버에서 일치하는
Destination을 조회해 FK를 연결한다. `region` 앞뒤 공백은 제거하고,
비어 있거나 미등록된 `region`은 `400 Bad Request`로 거부한다.
`destination_id`를 요청자가 직접 지정하는 방식은 지원하지 않는다.

## 7. 최근 검색 및 최근 장소 API

### 7.1 최근 검색어 조회

`GET /api/recent-searches` — 사용자

최신순 최대 10개를 반환한다.

```json
[
  {
    "id": 3,
    "keyword": "제주 맛집",
    "searchedAt": "2026-09-26T15:20:30"
  }
]
```

### 7.2 최근 검색어 단건 삭제

`DELETE /api/recent-searches/{id}` — 사용자/소유자

성공: `204 No Content`. 본인 기록이 아니거나 존재하지 않으면 `400`이다.

### 7.3 최근 검색어 전체 삭제

`DELETE /api/recent-searches` — 사용자

성공: `204 No Content`.

### 7.4 최근 본 장소 조회

`GET /api/recent-places` — 사용자

성공: `200 OK`, `PlaceResponse[]`.

현재 컨트롤러에는 최근 본 장소 기록 API가 없고 장소 단건 조회도 기록 서비스를
호출하지 않는다. 다른 코드 경로에서 기록하지 않으면 목록이 비어 있을 수 있다.

## 8. 폴더 API

### 8.1 폴더 생성

`POST /api/folders` — 사용자

```json
{
  "name": "제주 맛집"
}
```

이름은 trim 후 빈 값일 수 없다. 성공: `200 OK`, `폴더 생성 완료`.

### 8.2 내 폴더 조회

`GET /api/folders` — 사용자

```json
[
  {
    "id": 1,
    "name": "제주 맛집"
  }
]
```

### 8.3 폴더에 장소 저장

`POST /api/folders/{folderId}/places/{placeId}` — 사용자/폴더 소유자

성공: `200 OK`, `장소 저장 완료`. 이미 저장되어 있으면 중복 생성 없이 같은
성공 응답을 반환한다.

### 8.4 폴더에서 장소 삭제

`DELETE /api/folders/{folderId}/places/{placeId}` — 사용자/폴더 소유자

성공: `200 OK`, `장소 삭제 완료`. 저장되지 않은 장소면 `400`이다.

### 8.5 폴더의 장소 조회

`GET /api/folders/{folderId}/places` — 사용자/폴더 소유자

성공: `200 OK`, `PlaceResponse[]`. 다른 사용자의 폴더 접근은 `403`이다.

## 9. 리뷰 API

### 9.1 리뷰 작성

`POST /api/places/{placeId}/reviews` — 사용자

```json
{
  "comment": "경치가 좋아요.",
  "rating": 4.5
}
```

성공: `200 OK`, `리뷰 작성 완료`.

현재 평점 범위(주석상 0.0~5.0), 댓글 길이, 중복 리뷰에 대한 입력 검증이 없다.

### 9.2 장소 리뷰 조회

`GET /api/places/{placeId}/reviews` — 사용자

```json
[
  {
    "id": 1,
    "email": "user@example.com",
    "comment": "경치가 좋아요.",
    "rating": 4.5
  }
]
```

현재 응답에 작성자 이메일이 포함된다.

## 10. 문의 API

### 10.1 문의 등록

`POST /api/inquiries` — 사용자

```json
{
  "title": "일정 문의",
  "content": "일정 최적화 기준이 궁금합니다."
}
```

성공: `200 OK`, `문의 접수 완료`.

### 10.2 내 문의 조회

`GET /api/inquiries` — 사용자

```json
[
  {
    "id": 1,
    "title": "일정 문의",
    "content": "일정 최적화 기준이 궁금합니다.",
    "userEmail": "user@example.com",
    "answer": null,
    "answered": false
  }
]
```

Java 필드명은 `isAnswered`지만 Lombok getter/Jackson 규칙에 따라 JSON 속성명은
`answered`가 된다.

### 10.3 전체 문의 조회

`GET /api/inquiries/admin` — 관리자

성공: `200 OK`, 모든 사용자의 `InquiryResponse[]`.

### 10.4 문의 답변 등록

`POST /api/inquiries/admin/{id}/answer` — 관리자

요청은 DTO가 아닌 문자열 하나다. `Content-Type: text/plain`을 권장한다.

```text
확인 후 수정했습니다.
```

`application/json`이라면 올바른 JSON 문자열이어야 한다.

```json
"확인 후 수정했습니다."
```

성공: `200 OK`, `답변 등록 완료`.

## 11. 마이페이지 API

### 11.1 내 활동 통계 조회

`GET /api/mypage/stats` — 사용자

```json
{
  "visitedPlacesCount": 5,
  "savedPlacesCount": 12,
  "reviewsCount": 3
}
```

## 12. 프론트엔드 연동 체크 포인트

1. 로컬 로그인 응답은 `{ "token": ... }`이 아니라 JWT 문자열 자체다.
2. 소셜 로그인 응답은 `token`, `tokenType`, `newUser` JSON 객체다.
3. 보호 API의 인증 누락/무효 응답은 현재 `403`이다.
4. 생성 API도 대부분 `201 Created`가 아닌 `200 OK`를 사용한다.
5. 삭제 API 대부분은 `200`과 문자열, 최근 검색 삭제만 `204`다.
6. 여행과 폴더 자원은 인증 사용자 기준 소유권 검사를 수행한다.
7. `isNextDay`는 고정 장소의 자정 이후 일정을 표현한다.
8. 장소 검색은 조회와 동시에 최근 검색어를 변경한다.
9. 장소 조회/추천 일부는 DTO가 아니라 JPA 엔티티를 직접 반환한다.
10. 현재 오류 응답은 모든 예외에 대해 정규화되어 있지 않다.
11. Google authorize는 토큰 없이 호출하며, 설정 누락 시 빈 `403`이 아니라 안전한
    `503` JSON을 처리해야 한다.

## 13. 현재 배포 연동 상태

이 명세는 위 기준 브랜치의 소스 계약이다. 아래 내용은 2026-09-28 KST에
`http://3.27.110.86:8080` 배포본을 다시 확인한 결과다.

| 확인 항목 | 확인 결과 |
|---|---|
| Google authorize 응답 | 비로그인 요청에 `200 OK`; `authorizationUrl`, `state` 반환 |
| 실행 OpenAPI | Google/Kakao의 authorize/login 4개 경로 모두 노출 |
| Google 콜백 URI | `https://noman-go.netlify.app/oauth/google/callback` |
| 로컬 프론트 CORS | `http://localhost:3000` GET 및 preflight 허용 |
| 배포 프론트 CORS | `https://noman-go.netlify.app` GET 및 preflight 허용 |
| 배포 아티팩트 식별 | 실제 JAR/이미지 커밋 해시는 서버 접근 권한이 없어 미확인 |

2026-09-26에 확인했던 빈 `403`과 OAuth 컨트롤러 매핑 누락 문제는 현재 배포본에서
재현되지 않는다. 배포 OpenAPI와 Google authorize 응답은 이 문서의 백엔드 계약과
일치한다.

이 확인은 공개 authorize 엔드포인트와 브라우저 CORS 계약을 대상으로 한다. 실제
Google 계정 동의, 프론트엔드 콜백, 인가 코드 교환, Noman-Go JWT 발급, 재로그인,
state 재사용 거부까지 포함하는 전체 브라우저 흐름은 이번 확인 범위에 포함하지
않았다. `authorizationUrl`, OAuth state, 인가 코드, JWT 및 provider access token은
로그나 문서에 기록하지 않는다.
