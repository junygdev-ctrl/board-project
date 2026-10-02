## 보안 관련 기능

### Authentication

- 회원가입
- POST /api/auth/signup
- 본문 데이터: name, username, password
- 발생 가능한 예외:
  - 아이디 중복
  - 유효성 위반
    - 필드가 NULL로 채워진 경우
    - name 필드가 30자를 초과하는 경우
    - 


- 로그인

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
