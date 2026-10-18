# 1F-B / 좋아요 백엔드: DB 배포 절차

**이 폴더의 SQL은 애플리케이션에서 자동 실행되지 않는 수동 마이그레이션 초안입니다.**

1. `1F-B-preflight-readonly.sql`을 개발/테스트 MySQL에서 실행하고 `SHOW CREATE TABLE` 결과를 확인합니다. `folder`, `saved_place` 실제 테이블/컬럼이 SQL과 같아야 합니다. `(folder_id, place_id)` 중복이 있으면 **중단**, 기존 데이터를 임의 정리하지 않습니다.
2. 실제 DB 백업을 보관하고 **백업 복원 가능성을 확인**합니다. `JPA_DDL_AUTO=update`가 먼저 컬럼을 변경하지 않도록, 새 백엔드를 먼저 실행하지 않습니다.
3. 승인 후 `1F-B-01-favorites-schema.sql`을 **해당 DB에서 딱 한 번** 실행합니다. MySQL DDL은 자동 커밋되므로 도중 실패 시 어떤 단계가 적용됐는지 확인 후 별도 복구 계획을 수립해야 합니다. 실패한 파일을 통째로 재실행하지 않습니다.
4. `1F-B-postflight-readonly.sql`로 데이터와 제약을 확인하고, `JPA_DDL_AUTO=validate` 환경에서 백엔드를 실행합니다. 개발 환경에서 처음에는 기존 애플리케이션 스키마 검증 관련 별도 설정 문제를 점검해야 할 수 있습니다.
5. 실제 로그인을 이용해 `GET /api/folders`가 **이름으로 기존 폴더를 재사용하지 않고**, FAVORITES 기본 폴더를 한 개 생성하는지 확인합니다. `GET /api/favorites`, `PUT/DELETE /api/favorites/places/{placeId}`, `GET /api/places/engagement?ids=1,2`를 점검합니다. 다른 사용자 폴더와 일반 폴더 저장은 변경되지 않아야 합니다.

**계약**
- `GET /api/folders`의 각 항목에 `systemType` 필드를 추가합니다. 일반 폴더는 `null`, 기본 폴더는 `"FAVORITES"`입니다. 기존 `id`, `name`은 그대로입니다.
- `GET /api/favorites` (로그인): `{ "folderId": 123, "placeIds": [1, 2] }`
- `PUT /api/favorites/places/{placeId}` (로그인): `{ "placeId": 1, "liked": true, "likeCount": 4 }`; 중복 PUT 무해.
- `DELETE /api/favorites/places/{placeId}` (로그인): `{ "placeId": 1, "liked": false, "likeCount": 3 }`; 중복 DELETE 무해.
- `GET /api/places/engagement?ids=1,2` (공개): `[{ "placeId": 1, "likeCount": 4, "reviewCount": 8 }, ...]`; 1~100개 ID, 지정한 순서로 반환, 누락 카운트 0. 동일 사용자의 FAVORITES 소속은 최대 한 번 집계됩니다.

**주의**: 프론트엔드 하트 버튼은 후속 1F-B-2에서 연결합니다. 일반 폴더 소속 여부(`isSaved`)를 좋아요 여부(`isLiked`)로 해석하면 안 됩니다. 백엔드/DB 검증 전에는 프론트엔드에서 새 API를 호출하지 마세요.
