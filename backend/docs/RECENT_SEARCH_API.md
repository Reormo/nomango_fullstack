# 최근 검색어 API

모든 요청은 Noman-Go JWT를 `Authorization: Bearer <token>` 헤더로 전달해야
합니다. 최근 검색어는 인증된 사용자별로 분리되며 최대 10개를 유지합니다.

## 장소 검색

`GET /api/places/search?keyword={검색어}`

- 장소 이름, 지역, 테마, 주소에서 일부 일치 항목을 검색합니다.
- 검색어의 앞뒤 공백과 연속 공백을 정리합니다.
- 검색을 실행하면 해당 사용자의 최근 검색어에 자동으로 기록합니다.
- 같은 검색어를 다시 검색하면 별도 행을 만들지 않고 최신 항목으로 올립니다.
- 빈 검색어와 100자를 초과한 검색어는 HTTP 400으로 거절합니다.

응답 예시:

```json
[
  {
    "id": 1,
    "region": "서울",
    "name": "서울 숲",
    "theme": "HEALING",
    "description": "장소 설명",
    "address": "서울특별시 성동구",
    "latitude": 37.5444,
    "longitude": 127.0374,
    "placeCategory": "NATURE",
    "placeCategoryLabel": "자연"
  }
]
```

## 최근 검색어 조회

`GET /api/recent-searches`

최신순으로 최대 10개를 반환합니다.

```json
[
  {
    "id": 12,
    "keyword": "서울 맛집",
    "searchedAt": "2026-09-25T14:30:00"
  }
]
```

## 최근 검색어 삭제

- 한 건 삭제: `DELETE /api/recent-searches/{id}`
- 전체 삭제: `DELETE /api/recent-searches`

성공 응답은 HTTP 204입니다. 다른 사용자의 검색어 ID로는 삭제할 수 없습니다.

## 프런트엔드 연결

검색 입력이 확정될 때 `/api/places/search`를 호출하고, 검색창에 포커스가
들어오면 `/api/recent-searches` 결과를 표시합니다. 항목별 삭제와 전체 삭제는
각 DELETE API에 연결합니다.
