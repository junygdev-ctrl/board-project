package com.example.myProject.api.member;

import com.example.myProject.domain.member.exception.DuplicateUsernameException;
import com.example.myProject.domain.member.MemberController;
import com.example.myProject.domain.member.dto.MemberCreateDto;
import com.example.myProject.domain.member.MemberService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// 컨트롤러 계층만 띄우는 슬라이스 테스트. Tomcat 없이 DispatcherServlet을 직접 호출한다.
@WebMvcTest(MemberController.class)
// JWT 방식이라 CSRF가 불필요하고, 이 테스트의 관심사는 컨트롤러 동작이므로 시큐리티 필터 체인은 끈다.
// (인증/인가 규칙 검증은 api/security 패키지 테스트에서 다룬다.)
@AutoConfigureMockMvc(addFilters = false)
class MemberSignUpApiTest {

    private static final String SIGN_UP_URL = "/api/auth/signup";

    private static final String REQUEST_BODY = """
            {
              "name": "홍길동",
              "username": "hong123",
              "password": "password1234!"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    // 서비스는 진짜 대신 Mock으로 채워 넣는다. (Spring Boot 3.4+ : @MockBean 대체)
    @MockitoBean
    private MemberService memberService;

    @Test
    @DisplayName("회원가입에 성공하면 201 CREATED를 반환한다")
    void signUp_success_returnsCreated() throws Exception {
        // given: Mock 서비스는 별도 설정이 없으면 예외 없이 정상 종료된다

        // when & then
        mockMvc.perform(post(SIGN_UP_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_BODY))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("요청 JSON의 name, username, password가 MemberDto에 바인딩되어 서비스로 전달된다")
    void signUp_bindsRequestBodyToDto() throws Exception {
        // when
        mockMvc.perform(post(SIGN_UP_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_BODY))
                .andExpect(status().isCreated());

        // then: 서비스가 받은 DTO를 가로채서 필드 값을 확인한다
        ArgumentCaptor<MemberCreateDto> captor = ArgumentCaptor.forClass(MemberCreateDto.class);
        verify(memberService).createMember(captor.capture());
        MemberCreateDto bound = captor.getValue();

        assertThat(bound.getName()).isEqualTo("홍길동");
        assertThat(bound.getUsername()).isEqualTo("hong123");
        assertThat(bound.getPassword()).isEqualTo("password1234!");
    }

    @Test
    @DisplayName("아이디가 중복되면 409 Conflict와 에러 메시지를 응답 바디에 담아 반환한다")
    void signUp_duplicateUsername_returnsConflict() throws Exception {
        // given: 서비스가 아이디 중복 예외를 던지는 상황
        doThrow(new DuplicateUsernameException("이미 사용 중인 아이디입니다."))
                .when(memberService).createMember(any());

        // when & then
        mockMvc.perform(post(SIGN_UP_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_BODY))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("이미 사용 중인 아이디입니다."));
    }

    @Test
    @DisplayName("이름이 30자를 초과하면 400 Bad Request를 반환하고 서비스는 호출되지 않는다")
    void signUp_nameTooLong_returnsBadRequest() throws Exception {
        // given: 31자 이름
        String body = signUpBody("a".repeat(31), "hong123", "password1234!");

        // when & then
        mockMvc.perform(post(SIGN_UP_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(memberService);
    }

    // @ParameterizedTest: 같은 테스트 본문을 입력값만 바꿔 여러 번 실행한다. (@Test 대신 사용)
    //   name 속성은 각 실행의 표시 이름이며, {index}는 실행 순번, {0}은 첫 번째 파라미터(blankName) 값이다.
    @ParameterizedTest(name = "[{index}] 이름이 \"{0}\"이면 400을 반환한다")
    @NullAndEmptySource // @NullAndEmptySource: null과 빈 문자열("")을 파라미터로 자동 주입한다. (String 같은 참조 타입 파라미터에 사용)
    @ValueSource(strings = {" ", "   "}) // @ValueSource: 직접 지정한 값들을 파라미터로 주입한다. 위 소스와 함께 쓰면 입력값이 합쳐져 모두 실행된다.
    @DisplayName("이름이 비어 있거나 공백뿐이면 400 Bad Request를 반환하고 서비스는 호출되지 않는다")
    // 매개변수(blankName) 주입: 직접 호출하지 않고 JUnit이 소스 애너테이션의 값을 하나씩 꺼내 메서드를 호출하며 넘겨준다.
    //   (예: signUp_nameIsBlank_returnsBadRequest(null), (""), (" "), ("   ") 순서로 4번 호출)
    //   주입은 이름이 아니라 위치(순서)와 타입으로 이뤄지므로 매개변수 이름은 자유롭게 지어도 된다.
    //   이는 Spring DI가 아니라 JUnit의 ParameterResolver 확장 메커니즘이다.
    void signUp_nameIsBlank_returnsBadRequest(String blankName) throws Exception {
        // given
        String body = signUpBody(blankName, "hong123", "password1234!");

        // when & then
        mockMvc.perform(post(SIGN_UP_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(memberService);
    }

    @ParameterizedTest(name = "[{index}] 아이디가 \"{0}\"이면 400을 반환한다")
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    @DisplayName("아이디가 비어 있거나 공백뿐이면 400 Bad Request를 반환하고 서비스는 호출되지 않는다")
    void signUp_usernameIsBlank_returnsBadRequest(String blankUsername) throws Exception {
        // given
        String body = signUpBody("홍길동", blankUsername, "password1234!");

        // when & then
        mockMvc.perform(post(SIGN_UP_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(memberService);
    }

    @ParameterizedTest(name = "[{index}] 아이디가 \"{0}\"이면 길이 제한(5~20자) 위반으로 400을 반환한다")
    @ValueSource(strings = {
            "abcd",                  // 4자
            "abcdefghij1234567890a"  // 21자
    })
    @DisplayName("아이디 길이가 5~20자를 벗어나면 400 Bad Request와 메시지를 반환하고 서비스는 호출되지 않는다")
    void signUp_usernameLengthOutOfRange_returnsBadRequest(String invalidUsername) throws Exception {
        // given
        String body = signUpBody("홍길동", invalidUsername, "password1234!");

        // when & then
        mockMvc.perform(post(SIGN_UP_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("아이디는 5~20자여야 합니다."));

        verifyNoInteractions(memberService);
    }

    @ParameterizedTest(name = "[{index}] 비밀번호가 \"{0}\"이면 400을 반환한다")
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    @DisplayName("비밀번호가 비어 있거나 공백뿐이면 400 Bad Request를 반환하고 서비스는 호출되지 않는다")
    void signUp_passwordIsBlank_returnsBadRequest(String blankPassword) throws Exception {
        // given
        String body = signUpBody("홍길동", "hong123", blankPassword);

        // when & then
        mockMvc.perform(post(SIGN_UP_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(memberService);
    }

    @ParameterizedTest(name = "[{index}] 비밀번호가 \"{0}\"이면 길이 제한(8~20자) 위반으로 400을 반환한다")
    @ValueSource(strings = {
            "abc12!@",              // 7자
            "abcd1234!@#$abcd12345" // 21자
    })
    @DisplayName("비밀번호 길이가 8~20자를 벗어나면 400 Bad Request를 반환하고 서비스는 호출되지 않는다")
    void signUp_passwordLengthOutOfRange_returnsBadRequest(String invalidPassword) throws Exception {
        // given: 조합 조건(문자+숫자+기호)은 만족하고 길이만 위반하는 비밀번호
        String body = signUpBody("홍길동", "hong123", invalidPassword);

        // when & then
        mockMvc.perform(post(SIGN_UP_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(memberService);
    }

    @ParameterizedTest(name = "[{index}] 비밀번호가 \"{0}\"이면 조합 조건 위반으로 400을 반환한다")
    @ValueSource(strings = {"123456789", "wnsduddl", "!@!#!!$@%!@"})
    @DisplayName("비밀번호가 한 종류의 문자로만 구성되면 400 Bad Request를 반환하고 서비스는 호출되지 않는다")
    void signUp_passwordSingleCharacterType_returnsBadRequest(String invalidPassword) throws Exception {
        // given: 길이는 정상이지만 조합 조건만 위반하는 비밀번호
        String body = signUpBody("홍길동", "hong123", invalidPassword);

        // when & then
        mockMvc.perform(post(SIGN_UP_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(memberService);
    }

    private String signUpBody(String name, String username, String password) {
        return """
                {
                  "name": %s,
                  "username": %s,
                  "password": %s
                }
                """.formatted(toJsonValue(name), toJsonValue(username), toJsonValue(password));
    }

    // null이면 따옴표 없는 JSON null로, 아니면 문자열 리터럴로 감싼다
    private String toJsonValue(String value) {
        return value == null ? "null" : "\"" + value + "\"";
    }
}
