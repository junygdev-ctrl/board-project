# board-project

JWT 인증 기반의 게시판 REST API 서버. 회원가입·로그인 후 게시글 작성, 조회, 검색, 수정, 삭제 가능. Thymeleaf 화면이 같은 API를 호출.

## 만든 이유

Spring 기반 백엔드를 직접 만들어 보면서 익히기 위해, 간단한 CRUD 기능을 구현하기 좋은 **게시판 프로젝트**를 진행하기로 결정.

처음에는 폼 로그인과 세션으로 동작하던 게시판, 아래 순서로 구조 변경.

1. 폼 + 세션 기반 게시판 (Thymeleaf 서버 렌더링)
2. Spring Security 적용, 비밀번호 BCrypt 암호화
3. JSON 기반 REST API와 JWT 인증으로 전환
4. 테스트를 먼저 작성하고 기능을 구현하는 방식으로 회원가입 API 재정비

## 기술 스택

- Java 17, Spring Boot 3.4.3, Gradle
- Spring Web, Bean Validation
- Spring Security, JWT (jjwt 0.12.3)
- Spring Data JPA, Querydsl 5.0.0
- H2 (인메모리)
- Thymeleaf, JavaScript (fetch)
- JUnit 5, Mockito, MockMvc

## 진행 상태

- [x] 회원가입 (비밀번호 BCrypt 암호화, 입력값 검증, 아이디 중복 검사)
- [x] 로그인 (JWT 발급, 유효 시간 1시간)
- [x] 게시글 CRUD (수정·삭제는 작성자 본인만 가능)
- [x] 게시글 목록 페이징 (10개씩), 제목·작성자 이름 검색
- [x] 내 게시글 목록
- [x] JWT 시크릿과 DB 비밀번호를 환경변수로 분리
- [x] 회원가입 API 테스트
- [ ] 로그인·게시글·인가 규칙 API 테스트
- [ ] 예외 응답 정리 (아래 "주요 API"의 알려진 문제 참고)
- [ ] 목록 최신순 정렬
- [ ] 목록 조회 N+1 쿼리 개선
- [ ] 게시글 본문 길이 제한 확장 (현재 255자)
- [ ] MySQL 전환
- [ ] API 문서 정리 (`docs/API.md`, Swagger UI)

## 실행 방법

JDK 17 필요.

1. 저장소 clone

   ```bash
   git clone https://github.com/junygdev-ctrl/board-project.git
   cd board-project
   ```

2. 환경변수 `JWT_SECRET` 설정. 32자 이상의 임의 문자열 필요, 미설정 시 애플리케이션 시작 불가.

   macOS / Linux / Git Bash

   ```bash
   export JWT_SECRET="<32자 이상의 임의 문자열>"
   ```

   Windows PowerShell

   ```powershell
   $env:JWT_SECRET = "<32자 이상의 임의 문자열>"
   ```

3. 아래 명령으로 실행. Windows 명령 프롬프트에서는 `gradlew.bat bootRun` 사용.

   ```bash
   ./gradlew bootRun
   ```

4. 브라우저에서 `http://localhost:8080/login` 접속

DB는 H2 인메모리, 애플리케이션 종료 시 데이터 삭제. 실행 중에는 `http://localhost:8080/h2-console`에서 JDBC URL `jdbc:h2:mem:testdb`, 사용자 `sa`로 접속해 테이블 확인 가능.

테스트도 `JWT_SECRET`이 설정된 상태에서 실행.

```bash
./gradlew test
```

API 직접 호출 시 `docs/postman/board-project.postman_collection.json`을 Postman으로 가져온 뒤 `baseUrl` 변수를 `http://localhost:8080`으로 설정.

## ERD

```mermaid
erDiagram
    MEMBER ||--o{ POST : "작성"
    MEMBER {
        bigint id PK
        varchar name "NOT NULL"
        varchar username "로그인 아이디"
        varchar password "BCrypt 해시"
        enum role "USER, ADMIN"
    }
    POST {
        bigint id PK
        varchar title "NOT NULL, 최대 1000자"
        varchar content "최대 255자"
        bigint member_id FK
    }
```

## 주요 API

| Method | URL | 설명 | 인증 |
|--------|-----|------|------|
| POST | /api/auth/signup | 회원가입 | 불필요 |
| POST | /api/auth/login | 로그인, 응답 헤더로 JWT 발급 | 불필요 |
| GET | /api/posts | 게시글 목록 조회 (`page`, `keyword`) | 필요 |
| GET | /api/posts/my | 내 게시글 목록 조회 (`page`, `keyword`) | 필요 |
| GET | /api/posts/{id} | 게시글 단건 조회 | 필요 |
| POST | /api/posts | 게시글 작성 | 필요 |
| PUT | /api/posts/{id} | 게시글 수정 (작성자만) | 필요 |
| DELETE | /api/posts/{id} | 게시글 삭제 (작성자만) | 필요 |

**인증 방식**

- 로그인 성공 시 토큰은 응답 본문이 아닌 응답 헤더 `Authorization: Bearer <토큰>`에 포함.
- 인증이 필요한 API는 요청 헤더에 같은 값을 넣어 호출.
- 로그인 요청은 `Content-Type: application/json`만 허용.

**요청 본문**

| API | 필드 |
|-----|------|
| 회원가입 | `name` (필수, 30자 이하), `username` (필수), `password` (필수) |
| 로그인 | `username`, `password` |
| 게시글 작성·수정 | `title` (필수, 1000자 이하), `content` (필수) |

**응답 코드**

| 상황 | 코드 |
|------|------|
| 회원가입·게시글 작성 성공 | 201 |
| 로그인·조회·수정·삭제 성공 | 200 |
| 입력값 검증 실패 | 400 |
| 로그인 실패 | 401 |
| 토큰 없이 인증이 필요한 API 호출 | 403 |
| 없는 게시글 조회·수정·삭제 | 404 |
| 이미 사용 중인 아이디로 회원가입 | 409 |

404와 409는 `{"message": "게시글이 없습니다."}` 형식의 본문 반환.

목록 조회는 `page`가 1부터 시작, 한 페이지에 10개 반환. `keyword`는 제목과 작성자 이름에서 부분 일치 검색, 응답은 Spring Data의 `Page` 형식(`content`, `totalElements`, `totalPages` 등).

**알려진 문제**

- 다른 사람의 게시글을 수정·삭제하려 하면 403이 아닌 500 반환.
- 형식이 잘못되었거나 만료된 토큰을 보내면 401이 아닌 500 반환.


## 설계 결정과 트러블슈팅


### 없는 게시글 조회 시 500 반환

- 문제: 존재하지 않는 id로 `GET /api/posts/{id}` 호출 시 404가 아닌 500 Internal Server Error 반환.
- 원인: `PostService.findById()`가 게시글을 찾지 못하면 `IllegalArgumentException`을 던지고, `GlobalExceptionHandler`가 이 예외를 500으로 변환. "요청한 자원이 없음"과 "서버 내부 오류"가 같은 예외로 표현되어 구분 불가.
- 해결: `PostNotFoundException`을 별도로 만들고, 예외 핸들러에서 이 예외만 404로 변환.
- 결과: 없는 id로 조회·수정·삭제 요청 시 404와 `{"message": "게시글이 없습니다."}` 반환.

### 게시글에 작성자 이름 대신 회원 외래 키를 저장

- 문제: 작성자 이름을 `author` 문자열로 게시글에 복사해 두면, 회원이 이름을 바꿀 때마다 그 회원이 쓴 모든 게시글의 `author`도 함께 수정 필요.
- 원인: 같은 값(회원 이름)이 `member`와 `post` 두 테이블에 중복 저장.
- 해결: `Post`가 `@ManyToOne`으로 `Member`를 참조(`member_id` 외래 키), 작성자 이름은 조회 시 회원에서 가져옴.
- 결과: 이름은 `member` 테이블 한 곳에만 저장, "본인 게시글만 수정·삭제" 검사도 이름이 아닌 회원 id 비교로 처리.
