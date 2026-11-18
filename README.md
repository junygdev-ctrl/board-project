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
- MySQL 8.0.46 (배포), H2 인메모리 (로컬 개발·테스트)
- Thymeleaf, JavaScript (fetch)
- JUnit 5, Mockito, MockMvc

## 진행 상태

- [x] 회원가입 (비밀번호 BCrypt 암호화, 입력값 검증, 아이디 중복 검사)
- [x] 동일 username 동시 가입 경쟁 조건 해결 (UNIQUE 제약 + 동시성 테스트)
- [x] 로그인 (JWT 발급, 유효 시간 1시간)
- [x] 게시글 CRUD (수정·삭제는 작성자 본인만 가능)
- [x] 게시글 목록 페이징 (10개씩), 제목·작성자 이름 검색
- [x] 내 게시글 목록
- [x] JWT 시크릿과 DB 비밀번호를 환경변수로 분리
- [x] 회원가입 API 테스트
- [x] 로그인 API 테스트 (성공 200, 실패 401)
- [ ] 게시글·인가 규칙 API 테스트
- [ ] 예외 응답 정리 (아래 "주요 API"의 알려진 문제 참고)
- [ ] 목록 최신순 정렬
- [x] 목록 조회 N+1 쿼리 개선
- [ ] 게시글 본문 길이 제한 확장 (현재 255자)
- [x] 배포 환경 MySQL 전환 (`prod` 프로필)
- [ ] API 문서 정리 (`docs/API.md`, Swagger UI)
  - springdoc 의존성은 추가됨, `SecurityConfig`에서 `/swagger-ui/**`, `/v3/api-docs/**` 경로 미허용 상태라 토큰 없이 접근 불가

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

   또는 `.env` 파일 사용. `application.yaml`이 프로젝트 루트의 `.env`를 자동으로 읽어 들임, `.env`는 git 추적 제외.

   ```bash
   cp .env.example .env   # 복사 후 JWT_SECRET 값 입력
   ```

3. 아래 명령으로 실행. Windows 명령 프롬프트에서는 `gradlew.bat bootRun` 사용.

   ```bash
   ./gradlew bootRun
   ```

4. 브라우저에서 `http://localhost:8080/login` 접속

위 방법은 로컬 실행, DB는 H2 인메모리 사용 (아래 "환경별 DB 설정" 참고).

테스트도 `JWT_SECRET`이 설정된 상태에서 실행.

```bash
./gradlew test
```

API 직접 호출 시 `docs/postman/board-project.postman_collection.json`을 Postman으로 가져온 뒤 `baseUrl` 변수를 `http://localhost:8080`으로 설정.

## 환경별 DB 설정

Spring 프로필로 환경 구분. 프로필 미지정 시 로컬(H2), `prod` 지정 시 배포(MySQL).

```
application.yaml        공통 설정 + 로컬 기본값 (H2 인메모리)
└─ application-prod.yaml  prod 프로필 활성화 시 위 값을 덮어씀 (MySQL)
```

### 로컬 (H2)

- 프로필 지정 없이 실행 시 적용. `./gradlew test`도 같은 설정 사용.
- JDBC URL `jdbc:h2:mem:testdb`, 사용자 `sa`.
- 인메모리 DB라 애플리케이션 종료 시 데이터 삭제.

### 배포 (MySQL)

- `SPRING_PROFILES_ACTIVE=prod`로 실행 시 적용.
- `application-prod.yaml`에서 `ddl-auto: validate`로 설정, 시작 시 엔티티와 테이블 구조가 일치하는지만 검증하고 테이블은 자동 생성·수정하지 않음. 스키마 변경은 DB에 직접 반영 필요 (예: `ALTER TABLE member ADD UNIQUE (username);`).
- SQL 로그 출력 끔, 에러 응답에서 예외 메시지·스택 트레이스 숨김.

필요한 환경변수

| 이름 | 설명 |
|------|------|
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `DB_HOST` | MySQL 서버 주소 (포트 3306 고정) |
| `DB_NAME` | 데이터베이스 이름 |
| `DB_PASSWORD` | `board_user` 계정 비밀번호 |
| `JWT_SECRET` | 로컬과 동일, 32자 이상 |

DB 사용자 이름은 `board_user`로 고정. MySQL에 데이터베이스와 계정을 미리 생성 필요.

```sql
CREATE DATABASE <DB_NAME> DEFAULT CHARACTER SET utf8mb4;
CREATE USER 'board_user'@'%' IDENTIFIED BY '<DB_PASSWORD>';
GRANT ALL PRIVILEGES ON <DB_NAME>.* TO 'board_user'@'%';
```

빌드 후 실행. 배포용 jar에는 로컬 전용 설정 `application-local.yaml` 미포함.

```bash
./gradlew bootJar
java -jar build/libs/myProject-0.0.1-SNAPSHOT.jar
```

## ERD

```mermaid
erDiagram
    MEMBER ||--o{ POST : "작성"
    MEMBER {
        bigint id PK
        varchar name "NOT NULL, 최대 30자"
        varchar username "UNIQUE, NOT NULL, 최대 50자, 로그인 아이디"
        varchar password "NOT NULL, BCrypt 해시"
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
| 형식이 잘못되었거나 만료된 토큰으로 호출 | 401 |
| 토큰 없이 인증이 필요한 API 호출 | 403 |
| 없는 게시글 조회·수정·삭제 | 404 |
| 이미 사용 중인 아이디로 회원가입 | 409 |

400·404·409는 `{"message": "게시글이 없습니다."}` 형식의 본문 반환. 로그인 실패(401)는 `{"status": 401, "message": "아이디 및 비밀번호를 다시 확인해주세요."}` 형식으로, `status` 필드가 추가로 포함.

목록 조회는 `page`가 1부터 시작, 한 페이지에 10개 반환. `keyword`는 제목과 작성자 이름에서 부분 일치 검색, 응답은 Spring Data의 `Page` 형식(`content`, `totalElements`, `totalPages` 등).

**알려진 문제**

- 다른 사람의 게시글을 수정·삭제하려 하면 403이 아닌 500 반환.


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

### 게시글 목록 조회 시 N+1 쿼리 발생

- 문제: `GET /api/posts`로 게시글 10개를 조회하면 게시글 SELECT 1번에 작성자(`member`) SELECT 10번이 더해져 총 11번의 쿼리 실행. 페이지 크기가 커질수록 쿼리 수도 함께 증가.
- 원인: `Post.member`가 지연 로딩(`FetchType.LAZY`)이라 게시글만 조회하면 `member`는 빈 프록시 상태. 목록을 DTO로 변환하는 과정에서 `getWriterName()`이 호출될 때마다 게시글별로 `member`를 개별 조회. 검색 조건의 `post.member.name`은 필터링용 암묵적 JOIN일 뿐이라 `member`를 채워 주지 않음.
- 해결: `PostRepositoryCustomImpl.searchByKeyword`에 `leftJoin(post.member, member).fetchJoin()`을 명시해 게시글과 작성자를 한 번의 쿼리로 함께 조회. 전체 개수를 세는 count 쿼리에는 fetch join을 쓰지 않고 기존대로 유지.

  ```java
  queryFactory
          .selectFrom(post)
          .leftJoin(post.member, member).fetchJoin() // 작성자까지 한 번에 로딩
          .where(titleOrMemberNameContains(keyword))
          .offset(pageable.getOffset())
          .limit(pageable.getPageSize())
          .fetch();
  ```

- 결과: 목록 조회 쿼리가 11번에서 1번으로 감소 (count 쿼리 1번은 별도). `application.yaml`의 `show-sql`, `format_sql` 설정으로 실행된 SQL을 로그에서 확인 가능.
- 참고
  - `@ManyToOne`(N:1) 대상 fetch join은 결과 행 수가 늘지 않아 `offset`/`limit` 페이징과 함께 써도 안전. 컬렉션(1:N) fetch join은 메모리 페이징 문제가 생기므로 별도 대응 필요.
  - `GET /api/posts/my`는 조회 결과의 작성자가 모두 본인 한 명이라 `member` 조회가 최대 1번에 그쳐 영향이 작으므로 이번에는 적용하지 않음.

### 동일 username 동시 회원가입 시 중복 저장 (경쟁 조건)

- 문제: 같은 username으로 회원가입 요청이 동시에 들어오면 중복 아이디의 회원이 여러 건 저장.
- 원인: `createMember()`가 `findByUsername()`으로 중복을 확인한 뒤 저장하는 구조(check-then-act)라 조회와 저장이 원자적이지 않음. 두 요청이 모두 "없음"을 확인한 직후 둘 다 INSERT 수행. DB에도 `username` UNIQUE 제약이 없어 막지 못함.
- 해결: 중복 방지의 최종 책임을 애플리케이션 조회가 아닌 DB 제약으로 이동.
  - `Member.username`에 `@Column(unique = true)` 지정.
  - `save()` 대신 `saveAndFlush()` 사용. `save()`는 INSERT가 트랜잭션 커밋 시점까지 미뤄져 `try-catch` 밖에서 예외가 발생하므로, 즉시 flush해 예외를 메서드 안에서 처리.
  - DB의 `DataIntegrityViolationException`을 `DuplicateUsernameException`으로 변환해 409 응답 유지.

  ```java
  try {
      memberRepository.saveAndFlush(member); // INSERT를 즉시 실행해 UNIQUE 위반을 이 자리에서 감지
  } catch (DataIntegrityViolationException e) {
      throw new DuplicateUsernameException("이미 사용 중인 아이디입니다.");
  }
  ```

- 결과: `MemberServiceConcurrencyTest`에서 동일 username으로 10개 스레드가 동시에 가입 요청 시 1건만 저장, 나머지 9건은 `DuplicateUsernameException`으로 처리됨을 확인. `CountDownLatch`로 모든 스레드를 같은 시점에 출발시켜 경쟁 상황 재현.
- 참고
  - 기존 `findByUsername()` 선조회는 일반적인 중복을 빠르게 알려 주는 용도로 유지. 동시 요청까지 막는 실제 보장은 DB UNIQUE 제약.
  - `prod` 프로필은 `ddl-auto: validate`라 UNIQUE 제약이 자동 반영되지 않으므로 RDS 테이블에 직접 적용.
