# board-project

JWT 인증 기반의 게시판 REST API 서버. 회원가입·로그인 후 게시글 작성, 조회, 검색, 수정, 삭제 가능. Thymeleaf 화면이 같은 API를 호출.

## 화면

### 게시글 목록
![게시글 목록](docs/images/list.png)

### 내 게시글
![내 게시글](docs/images/my-posts.png)

### 로그인·회원가입
![로그인](docs/images/login.png)

### 만든 이유

Spring 기반 백엔드를 직접 만들어 보면서 익히기 위해, 간단한 CRUD 기능을 구현하기 좋은 **게시판 프로젝트**를 진행하기로 결정.

처음에는 폼 로그인과 세션으로 동작하던 게시판, 아래 순서로 구조 변경.

1. 폼 + 세션 기반 게시판 (Thymeleaf 서버 렌더링)
2. Spring Security 적용, 비밀번호 BCrypt 암호화
3. JSON 기반 REST API와 JWT 인증으로 전환
4. 테스트를 먼저 작성하고 기능을 구현하는 방식으로 회원가입 API 재정비

## 주요 기능

- [x] 회원가입 (비밀번호 BCrypt 암호화, 입력값 검증, 아이디 중복 검사)
- [x] 회원가입 동시 요청 시 아이디 중복 방지
- [x] 로그인 (Access 토큰 1시간 + Refresh 토큰 7일, Refresh는 HttpOnly 쿠키로 발급)
- [x] Refresh 토큰 재발급 (Rotation, 사용한 토큰 재사용 차단)
- [x] 로그아웃 (Refresh 토큰 DB 삭제 + 쿠키 만료)
- [x] 401 응답 시 토큰 재발급 후 요청 재시도 (동시 요청이어도 재발급은 1회)
- [x] 게시글 CRUD (수정·삭제는 작성자 본인만 가능)
- [x] 게시글 목록 페이징 (10개씩, 최신순), 제목·작성자 이름 검색
- [x] 내 게시글 목록
- [x] 게시글 작성일·수정일 자동 기록 (JPA Auditing)
- [x] JWT 시크릿과 DB 비밀번호를 환경변수로 분리
- [x] 회원가입 API 테스트
- [x] 회원가입 동시성 테스트 (같은 아이디로 10개 스레드 동시 가입)
- [x] 로그인 API 테스트 (성공 200, 실패 401)
- [x] JWT 필터 테스트
- [x] 로그아웃 API 테스트 (재발급 차단, 쿠키 만료)
- [x] 토큰 재발급 서비스 단위 테스트
- [x] 게시글 작성 입력값 검증 테스트
- [x] 게시글·인가 규칙 API 테스트
- [x] 게시글 목록 조회 API 테스트 (페이징·최신순, 제목·작성자 이름 검색)
- [x] 내 게시글 목록 API 테스트 (본인 글만 조회, 검색 시 다른 사람 글 제외)
- [x] 게시글 작성일·수정일 API 테스트
- [x] 목록 조회 N+1 쿼리 개선
- [x] 배포 환경 MySQL 전환 (`prod` 프로필)

## 기술 스택

- Java 17, Spring Boot 3.4.3, Gradle
- Spring Web, Bean Validation
- Spring Security, JWT (jjwt 0.12.3)
- Spring Data JPA, Querydsl 5.0.0
- MySQL 8.0.46 (배포), H2 인메모리 (로컬 개발·테스트)
- Thymeleaf, JavaScript (fetch)
- JUnit 5, Mockito, MockMvc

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

<details>
<summary><b>환경별 DB 설정</b></summary>

Spring 프로필로 환경 구분. 프로필 미지정 시 로컬(H2), `prod` 지정 시 배포(MySQL).

```
application.yaml        공통 설정 + 로컬 기본값 (H2 인메모리)
└─ application-prod.yaml  prod 프로필 활성화 시 위 값을 덮어씀 (MySQL)
```

#### 로컬 (H2)

- 프로필 지정 없이 실행 시 적용. `./gradlew test`도 같은 설정 사용.
- JDBC URL `jdbc:h2:mem:testdb`, 사용자 `sa`.
- 인메모리 DB라 애플리케이션 종료 시 데이터 삭제.

#### 배포 (MySQL)

- `SPRING_PROFILES_ACTIVE=prod`로 실행 시 적용.
- `ddl-auto: validate`라 테이블을 자동 생성하지 않고, 엔티티와 테이블 구조가 맞는지만 검사. `member`, `post`, `refresh_entity` 테이블을 아래 SQL로 미리 생성 필요.
- `refresh_entity.refresh` 컬럼은 `VARCHAR(512)` 필요. `validate`는 컬럼 길이를 검사하지 않으므로, 255로 만든 기존 테이블은 직접 변경: `ALTER TABLE refresh_entity MODIFY refresh VARCHAR(512);`
- SQL은 `show-sql` 없이 로거(`org.hibernate.SQL`)로만 출력해 중복 출력 방지.
- Spring 기본 에러 응답에서 예외 메시지·스택 트레이스 숨김. `GlobalExceptionHandler`가 처리하는 예외는 지정한 메시지를 그대로 반환.

필요한 환경변수

| 이름 | 설명 |
|------|------|
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `DB_HOST` | MySQL 서버 주소 (포트 3306 고정) |
| `DB_NAME` | 데이터베이스 이름 |
| `DB_PASSWORD` | `board_user` 계정 비밀번호 |
| `JWT_SECRET` | 로컬과 동일, 32자 이상 |
| `APP_COOKIE_SECURE` | 선택, 기본값 `false`. HTTPS로 서비스할 때 `true`로 설정하면 `refresh` 쿠키에 `Secure` 속성 추가. HTTP에서 `true`면 브라우저가 쿠키를 제대로 주고받지 않아 토큰 재발급 실패 |

DB 사용자 이름은 `board_user`로 고정. MySQL에 데이터베이스와 계정을 미리 생성 필요.

```sql
CREATE DATABASE <DB_NAME> DEFAULT CHARACTER SET utf8mb4;
CREATE USER 'board_user'@'%' IDENTIFIED BY '<DB_PASSWORD>';
GRANT ALL PRIVILEGES ON <DB_NAME>.* TO 'board_user'@'%';
```

이어서 테이블 생성. `post`가 `member`를 외래 키로 참조하므로 `member`를 먼저 생성.

```sql
USE <DB_NAME>;

CREATE TABLE member (
    id       BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name     VARCHAR(30)  NOT NULL,
    username VARCHAR(20)  NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role     ENUM('ADMIN', 'USER') NOT NULL
);

CREATE TABLE post (
    id         BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    title      VARCHAR(100) NOT NULL,
    content    TEXT         NOT NULL,
    member_id  BIGINT,
    created_at DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    FOREIGN KEY (member_id) REFERENCES member (id)
);

CREATE TABLE refresh_entity (
    id         BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(255),
    username   VARCHAR(255),
    refresh    VARCHAR(512),
    expiration DATETIME(6)
);
```

`post` 테이블을 이미 만들어 둔 경우, **새 jar를 실행하기 전에** 아래 SQL로 작성일·수정일 컬럼 추가. 기존 글의 두 시각은 SQL을 실행한 시각으로 채워짐.

```sql
ALTER TABLE post
    ADD COLUMN created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    ADD COLUMN updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6);
```

작성일·수정일은 서버 시간대로 기록되므로, 서버가 UTC여도 한국 시각으로 남도록 `-Duser.timezone=Asia/Seoul` 지정.

빌드 후 실행. 배포용 jar에는 로컬 전용 설정 `application-local.yaml` 미포함.

```bash
./gradlew bootJar
java -Duser.timezone=Asia/Seoul -jar build/libs/myProject-0.0.1-SNAPSHOT.jar
```

</details>

## 인증 흐름

### 1. 로그인

`LoginFilter`가 인증을 처리하고 토큰 2개를 발급.

```mermaid
sequenceDiagram
    participant B as 브라우저
    participant S as 서버
    participant D as DB

    B->>S: POST /api/auth/login (username, password)
    alt 아이디 또는 비밀번호가 빈 값
        S-->>B: 400
    else 입력값 정상
        S->>D: 회원 조회
        D-->>S: 회원 정보
        Note over S: BCrypt 비밀번호 비교
        alt 회원이 없거나 비밀번호 불일치
            S-->>B: 401
        else 인증 성공
            S->>D: Refresh 토큰 저장
            S-->>B: 200 (Access는 헤더, Refresh는 HttpOnly 쿠키)
            Note over B: Access 토큰을 localStorage에 저장
        end
    end
```

### 2. API 호출과 토큰 재발급

`JWTFilter`는 서명·만료·토큰 종류만 확인하고 회원 DB는 조회하지 않음. 401을 받으면 `auth.js`가 재발급 후 원래 요청을 1회 재시도.

```mermaid
sequenceDiagram
    participant B as 브라우저 (auth.js)
    participant S as 서버
    participant D as DB

    B->>S: API 요청 (Authorization 헤더에 Access 토큰)
    Note over S: JWTFilter - 서명, 만료, category=access 확인
    alt 토큰 정상
        S-->>B: API 응답
    else 토큰이 없거나 만료 또는 위변조
        S-->>B: 401
        B->>S: POST /api/auth/reissue (refresh 쿠키)
        Note over S: 서명, 만료 확인
        S->>D: 기존 Refresh 토큰 삭제
        D-->>S: 삭제된 행 수
        alt 삭제된 행이 있음
            S->>D: 새 Refresh 토큰 저장 (Rotation)
            S-->>B: 200 (새 Access 헤더, 새 Refresh 쿠키)
            B->>S: 원래 요청 재시도 (새 Access 토큰)
            S-->>B: API 응답
        else 삭제된 행이 없음 (이미 사용된 토큰) 또는 검증 실패
            S-->>B: 401
            Note over B: Access 토큰 삭제 후 /login 이동
        end
    end
```

### 3. 로그아웃

Refresh 토큰은 DB와 쿠키에서 모두 제거. 이미 발급된 Access 토큰은 만료 전까지 유효.

```mermaid
sequenceDiagram
    participant B as 브라우저 (auth.js)
    participant S as 서버
    participant D as DB

    B->>S: POST /api/auth/logout (refresh 쿠키)
    S->>D: Refresh 토큰 삭제
    S-->>B: 200 (refresh 쿠키 Max-Age=0)
    Note over B: Access 토큰 삭제 후 /login 이동
```

## ERD

```mermaid
erDiagram
    MEMBER ||--o{ POST : "작성"
    MEMBER {
        bigint id PK
        varchar name "NOT NULL"
        varchar username UK "로그인 아이디"
        varchar password "BCrypt 해시"
        enum role "USER, ADMIN"
    }
    POST {
        bigint id PK
        varchar title "NOT NULL, 최대 100자"
        text content "NOT NULL"
        bigint member_id FK
        datetime created_at "작성 시각"
        datetime updated_at "마지막 수정 시각"
    }
    REFRESH_ENTITY {
        bigint id PK
        varchar name
        varchar username "MEMBER.username과 문자열로 연결 (FK 없음)"
        varchar refresh "Refresh 토큰"
        datetime expiration "만료 시각"
    }
```

## 주요 API

| Method | URL | 설명 | 인증 |
|--------|-----|------|------|
| POST | /api/auth/signup | 회원가입 | 불필요 |
| POST | /api/auth/login | 로그인, Access 토큰(헤더)·Refresh 토큰(쿠키) 발급 | 불필요 |
| POST | /api/auth/reissue | Access·Refresh 토큰 재발급 | 불필요 (`refresh` 쿠키 필요) |
| POST | /api/auth/logout | 로그아웃, Refresh 토큰 삭제·쿠키 만료 | 불필요 |
| GET | /api/posts | 게시글 목록 조회 (`page`, `keyword`) | 필요 |
| GET | /api/posts/my | 내 게시글 목록 조회 (`page`, `keyword`) | 필요 |
| GET | /api/posts/{id} | 게시글 단건 조회 | 필요 |
| POST | /api/posts | 게시글 작성 | 필요 |
| PUT | /api/posts/{id} | 게시글 수정 (작성자만) | 필요 |
| DELETE | /api/posts/{id} | 게시글 삭제 (작성자만) | 필요 |

**인증 방식**

- 로그인 성공 시 Access 토큰은 응답 본문이 아닌 응답 헤더 `Authorization: Bearer <토큰>`에 포함.
- 인증이 필요한 API는 요청 헤더에 같은 값을 넣어 호출.
- Refresh 토큰은 `refresh` 쿠키(HttpOnly, 유효 7일, path `/api/auth`)로 발급되어, JavaScript에서 읽을 수 없고 `/api/auth/**` 요청에만 전송.
- `/api/auth/reissue` 호출 시 Access·Refresh 토큰을 모두 새로 발급하고, 기존 Refresh 토큰은 DB에서 삭제 (Rotation).
- 인증이 필요한 API에는 Access 토큰만 사용 가능. Refresh 토큰을 넣으면 401 반환.
- 로그인 요청은 `Content-Type: application/json`만 허용.

**요청 본문**

- **회원가입**: `name` (필수, 30자 이하), `username` (필수, 5~20자), `password` (필수, 8~20자, 공백 불가, 영문자·숫자·특수문자 중 2종류 이상)
- **로그인**: `username`, `password`
- **게시글 작성**: `title` (필수, 100자 이하), `content` (필수, 10,000자 이하)

**응답 코드**

- 201: 회원가입·게시글 작성 성공
- 200: 로그인·로그아웃·토큰 재발급·조회·수정·삭제 성공
- 400: 입력값 검증 실패 (로그인 아이디·비밀번호 빈 값 포함)
- 401: 로그인 실패
- 401: 형식이 잘못되었거나 만료된 토큰으로 호출
- 401: 토큰 없이 인증이 필요한 API 호출
- 401: Refresh 토큰이 없거나 만료·위변조되었거나 이미 사용된 토큰으로 재발급 요청
- 403: 다른 사람의 게시글 수정·삭제
- 404: 없는 게시글 조회·수정·삭제
- 409: 이미 사용 중인 아이디로 회원가입

400·403(게시글 접근 거부)·404·409·401(재발급 실패)은 `{"message": "게시글이 없습니다."}` 형식의 본문 반환. 로그인 실패(401)는 `{"status": 401, "message": "아이디 및 비밀번호를 다시 확인해주세요."}` 형식으로, `status` 필드가 추가로 포함. 토큰 없이 호출한 401은 상태 코드만 반환하고 본문은 없음. 로그인 입력값 검증 실패(400)는 `{"message": "아이디를 입력해주세요."}`처럼 어긴 규칙의 안내 메시지를 반환.

목록 조회는 `page`가 1부터 시작(1보다 작으면 1로 처리), 한 페이지에 10개 반환. `keyword`는 제목과 작성자 이름에서 부분 일치 검색, 응답은 Spring Data의 `Page` 형식(`content`, `totalElements`, `totalPages` 등).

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
          .orderBy(post.id.desc())
          .offset(pageable.getOffset())
          .limit(pageable.getPageSize())
          .fetch();
  ```

- 결과: 목록 조회 쿼리가 11번에서 1번으로 감소 (count 쿼리 1번은 별도). `application.yaml`의 `logging.level.org.hibernate.SQL: debug`와 `format_sql` 설정으로 실행된 SQL을 로그에서 확인 가능. `show-sql`은 같은 SQL이 중복 출력되어 꺼 둠.
- 참고
  - `@ManyToOne`(N:1) 대상 fetch join은 결과 행 수가 늘지 않아 `offset`/`limit` 페이징과 함께 써도 안전. 컬렉션(1:N) fetch join은 메모리 페이징 문제가 생기므로 별도 대응 필요.
  - `GET /api/posts/my`는 조회 결과의 작성자가 모두 본인 한 명이라 `member` 조회가 최대 1번에 그쳐 영향이 작으므로 이번에는 적용하지 않음.

### Refresh 토큰 재사용 방지 (Rotation)

- 문제: Refresh 토큰은 7일간 유효해서, 탈취되면 그 기간 동안 공격자가 계속 Access 토큰을 새로 발급받을 수 있음.
- 원인: JWT는 서명과 만료 시각만 검사하므로, 서버는 이미 사용된 토큰인지 구분 불가.
- 해결: 로그인 시 Refresh 토큰을 DB(`refresh_entity`)에 저장. `AuthService.reissueTokens`에서 서명·만료 검사 후 기존 토큰을 먼저 삭제하고, 삭제된 행이 없으면 이미 사용된 토큰으로 판단해 거부. 삭제된 행이 있을 때만 새 토큰을 저장. 존재 확인과 삭제를 나누면 같은 토큰의 동시 요청이 모두 확인을 통과할 수 있어, 삭제 결과 하나로 판단. 같은 초에 발급한 토큰끼리 문자열이 같아지지 않도록 `jti`(UUID)도 추가.
- 결과: 한 번 사용한 Refresh 토큰으로 다시 요청하면 401 반환. 프론트(`auth.js`)는 여러 요청이 동시에 401을 받아도 진행 중인 재발급 요청 하나를 공유해, 두 번째 재발급이 이미 삭제된 토큰으로 실패하는 문제를 방지.

### 회원가입 동시 요청 시 아이디 중복

- 문제: 같은 아이디로 동시에 가입 요청이 들어오면, 두 요청 모두 중복 검사를 통과해 같은 아이디가 여러 번 저장될 수 있음.
- 원인: `findByUsername`으로 조회한 뒤 저장하는 두 단계가 원자적이지 않아, 두 요청이 조회 시점에 모두 "없음" 결과를 받음 (경쟁 조건).
- 해결: `username` 컬럼에 `unique` 제약을 두고, `saveAndFlush`로 즉시 INSERT해 제약 위반을 서비스 안에서 감지. `DataIntegrityViolationException`을 `DuplicateUsernameException`으로 변환해 409 반환 (`MemberService.createMember`).
- 결과: `MemberServiceConcurrencyTest`에서 10개 스레드가 같은 아이디로 동시에 가입 시 1건만 저장되고 나머지 9건은 `DuplicateUsernameException` 발생 확인.

### 로그인 입력값 검증 실패 시 401 반환

- 문제: 아이디나 비밀번호를 빈 값으로 로그인하면, 비밀번호가 틀렸을 때와 같은 401 반환.
- 원인: `LoginFilter`가 입력값 검증 실패를 `AuthenticationServiceException`으로 던져, 인증 실패와 같은 방식으로 처리.
- 해결: 전용 예외 `InvalidLoginRequestException`을 만들고, `unsuccessfulAuthentication`에서 이 예외만 400으로 응답.
- 결과: 검증 실패는 400과 안내 메시지, 아이디·비밀번호 불일치는 401 반환.

### Refresh 토큰으로 API 인증이 통과

- 문제: Refresh 토큰을 `Authorization` 헤더에 넣어도 인증 성공. 1시간짜리 Access 토큰 대신 7일짜리 토큰으로 API 호출 가능.
- 원인: 두 토큰은 만료 시간만 다르고 담긴 정보가 같아, `JWTFilter`가 용도를 구분하지 못함.
- 해결: 토큰 생성 시 `category` claim(`access`/`refresh`)을 추가하고, `JWTFilter`는 `access`만 통과.
- 결과: Refresh 토큰으로 호출하면 401 반환 (`RefreshTokenAsAccessTest`).
- 참고: 토큰이 `refresh` 컬럼의 기본 길이 255를 넘을 수 있어 `@Column(length = 512)`로 확장.

### 로그아웃해도 Refresh 토큰이 남음

- 문제: 로그아웃 후에도 `refresh` 쿠키가 브라우저에 남고, DB의 토큰도 그대로라 재발급 가능한 상태.
- 원인: 로그아웃이 프론트의 Access 토큰만 삭제. `HttpOnly` 쿠키는 JavaScript로 삭제 불가.
- 해결: `POST /api/auth/logout` 추가. DB에서 토큰을 삭제하고, 발급 때와 같은 이름·경로의 쿠키를 `Max-Age=0`으로 응답.
- 결과: 로그아웃한 토큰으로 재발급 요청 시 401 반환 (`LogoutApiTest`).
- 참고: 이미 발급된 Access 토큰은 서버에 저장하지 않으므로 만료 전까지 유효.

### 타인의 게시글 삭제 시 로그인 화면으로 이동

- 문제: 다른 사람의 게시글을 삭제하려 하면 로그아웃되며 `/login`으로 이동.
- 원인: `auth.js`의 `authFetch()`가 401(인증 필요)과 403(권한 없음)을 똑같이 처리.
- 해결: 401만 토큰 삭제 후 로그인 화면으로 이동하고, 403은 호출한 화면에서 안내 문구 표시.
- 결과: 로그인 상태를 유지한 채 권한이 없다는 안내 표시.
