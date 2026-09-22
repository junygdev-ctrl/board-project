# API 명세서

이 프로젝트의 기본 CRUD 기능(회원, 게시글)에 대한 REST API 명세입니다.
모든 요청/응답 바디는 JSON(`application/json`)을 사용합니다.

## 인증 방식

- `/api/auth/signup`, `/api/auth/login`을 제외한 `/api/**` 요청은 인증이 필요합니다.
- 로그인 성공 시 서버가 발급한 JWT를 `Authorization: Bearer {token}` 헤더에 담아 요청해야 합니다.
- 인증 실패(토큰 없음/만료/위조) 시 `401 Unauthorized`가 반환됩니다.

---

## 1. 회원 (Member)

### 1.1 회원가입

| 항목 | 내용 |
|---|---|
| Method / URL | `POST /api/auth/signup` |
| 인증 필요 여부 | 불필요 |

**Request Body**

```json
{
  "name": "홍길동",
  "username": "hong123",
  "password": "P@ssw0rd!"
}
```

| 필드 | 타입 | 설명 |
|---|---|---|
| name | String | 이름 (최대 30자) |
| username | String | 로그인 아이디 (필수) |
| password | String | 비밀번호, 저장 시 BCrypt로 암호화됨 (필수) |

**Response**

- `201 Created`

```text
회원가입 성공
```

---

### 1.2 로그인

| 항목 | 내용 |
|---|---|
| Method / URL | `POST /api/auth/login` |
| 인증 필요 여부 | 불필요 |

**Request Body**

```json
{
  "username": "hong123",
  "password": "P@ssw0rd!"
}
```

**Response (성공)**

- `200 OK`
- Header: `Authorization: Bearer {JWT}`
  - 이후 모든 인증이 필요한 요청은 이 토큰을 `Authorization` 헤더에 담아 전송합니다.
  - 토큰 유효기간: 1시간

**Response (실패)**

- `401 Unauthorized` (아이디/비밀번호 불일치)

---

## 2. 게시글 (Post)

### 2.1 목록 조회 (전체)

| 항목 | 내용 |
|---|---|
| Method / URL | `GET /api/posts` |
| 인증 필요 여부 | 필요 |

**Query Parameter**

| 이름 | 타입 | 필수 | 기본값 | 설명 |
|---|---|---|---|---|
| page | int | N | 1 | 페이지 번호 (1부터 시작) |
| keyword | String | N | - | 제목 또는 작성자명 검색어 |

한 페이지당 10건, `id` 내림차순으로 정렬됩니다.

**Response**

- `200 OK`

```json
{
  "content": [
    { "id": 3, "title": "제목3", "writerName": "홍길동" },
    { "id": 2, "title": "제목2", "writerName": "김철수" }
  ],
  "totalElements": 2,
  "totalPages": 1,
  "number": 0,
  "size": 10
}
```

> 참고: 위 예시는 핵심 필드만 축약한 것입니다. 컨트롤러가 Spring Data의 `Page<T>`를 그대로 반환하기 때문에,
> 실제 응답에는 `pageable`, `sort`, `first`, `last`, `empty`, `numberOfElements` 등의 필드가 추가로 포함됩니다.

---

### 2.2 내 게시글 목록 조회

| 항목 | 내용 |
|---|---|
| Method / URL | `GET /api/posts/my` |
| 인증 필요 여부 | 필요 |

로그인한 사용자가 작성한 게시글만 조회합니다. Query Parameter는 2.1과 동일합니다(`page`, `keyword`).

**Response**: 2.1과 동일한 형식 (본인이 작성한 게시글만 포함)

---

### 2.3 단건 조회

| 항목 | 내용 |
|---|---|
| Method / URL | `GET /api/posts/{id}` |
| 인증 필요 여부 | 필요 |

**Path Variable**: `id` (Long) - 게시글 ID

**Response (성공)**

- `200 OK`

```json
{
  "id": 1,
  "name": "홍길동",
  "title": "제목",
  "content": "내용"
}
```

**Response (실패 - 존재하지 않는 게시글)**

- `500 Internal Server Error`

```json
{ "message": "게시글이 없습니다." }
```

---

### 2.4 생성

| 항목 | 내용 |
|---|---|
| Method / URL | `POST /api/posts` |
| 인증 필요 여부 | 필요 (작성자 = 로그인 사용자) |

**Request Body**

```json
{
  "title": "제목",
  "content": "내용"
}
```

| 필드 | 타입 | 검증 규칙 |
|---|---|---|
| title | String | 필수, 1000자 이내 |
| content | String | 필수 |

**Response (성공)**

- `201 Created`

```text
게시글 작성 성공
```

**Response (검증 실패)**

- `400 Bad Request` (title/content가 비어있는 경우)

---

### 2.5 수정

| 항목 | 내용 |
|---|---|
| Method / URL | `PUT /api/posts/{id}` |
| 인증 필요 여부 | 필요 (본인 게시글만 수정 가능) |

**Path Variable**: `id` (Long)

**Request Body**: 2.4 생성과 동일 (`title`, `content`)

**Response (성공)**

- `200 OK`

```text
게시글 수정 성공
```

**Response (실패 - 작성자 본인이 아닌 경우)**

- `500 Internal Server Error`

```json
{ "message": "본인 게시글만 수정할 수 있습니다." }
```

---

### 2.6 삭제

| 항목 | 내용 |
|---|---|
| Method / URL | `DELETE /api/posts/{id}` |
| 인증 필요 여부 | 필요 (본인 게시글만 삭제 가능) |

**Path Variable**: `id` (Long)

**Response (성공)**

- `200 OK`

```text
게시글 삭제 성공
```

**Response (실패 - 작성자 본인이 아닌 경우)**

- `500 Internal Server Error`

```json
{ "message": "본인 게시글만 삭제할 수 있습니다." }
```

---

## 3. 공통 에러 응답

`IllegalArgumentException`이 발생하는 모든 케이스(존재하지 않는 리소스, 권한 없음 등)는
`GlobalExceptionHandler`에서 아래 형식으로 통일되어 반환됩니다.

- HTTP Status: `500 Internal Server Error`
- Body:

```json
{ "message": "예외 메시지" }
```

> 참고: 현재는 비즈니스 예외가 모두 500으로 매핑되어 있습니다. 리소스 없음(404)/권한 없음(403) 등으로
> 세분화하는 것은 향후 개선 과제입니다.
