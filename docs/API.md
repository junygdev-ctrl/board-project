## 보안 관련 기능

### Authentication

- 회원가입
- POST /api/auth/signup
- 본문 데이터: name, username, password
- 발생 가능한 예외:
  - 아이디 중복 
  - 유효성 위반
    - 필드가 NULL 혹은 공백으로 채워진 경우
    - name 필드가 30자를 초과하는 경우
    - password가 길이 제한(8 ~ 20)을 초과하거나 형식이 맞지 않는 경우


- 로그인
- POST /api/auth/login
- 본문 데이터: username, password
- 발생 가능한 예외:
  - 아이디 불일치 TODO
  - 패스워드 불일치 TODO

### Authorization

-

## 사용자 시점 필요 기능

### Page

- 전체 게시글 리스트 화면 반환

### Post

- 게시글 작성
- 게시글 열람
- 내 게시글 수정
- 내 게시글 삭제

### Member

-
