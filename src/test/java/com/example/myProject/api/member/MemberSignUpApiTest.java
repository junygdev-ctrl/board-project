package com.example.myProject.api.member;

import com.example.myProject.domain.member.DuplicateUsernameException;
import com.example.myProject.domain.member.MemberController;
import com.example.myProject.domain.member.MemberDto;
import com.example.myProject.domain.member.MemberService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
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
        ArgumentCaptor<MemberDto> captor = ArgumentCaptor.forClass(MemberDto.class);
        verify(memberService).createMember(captor.capture());
        MemberDto bound = captor.getValue();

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

    @Test
    @DisplayName("이름이 NULL이면 400 Bad Request를 반환하고 서비스는 호출되지 않는다")
    void signUp_nameIsNull_returnsBadRequest() throws Exception {
        // given
        String body = signUpBody(null, "hong123", "password1234!");

        // when & then
        mockMvc.perform(post(SIGN_UP_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(memberService);
    }

    @Test
    @DisplayName("아이디가 NULL이면 400 Bad Request를 반환하고 서비스는 호출되지 않는다")
    void signUp_usernameIsNull_returnsBadRequest() throws Exception {
        // given
        String body = signUpBody("홍길동", null, "password1234!");

        // when & then
        mockMvc.perform(post(SIGN_UP_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(memberService);
    }

    @Test
    @DisplayName("비밀번호가 NULL이면 400 Bad Request를 반환하고 서비스는 호출되지 않는다")
    void signUp_passwordIsNull_returnsBadRequest() throws Exception {
        // given
        String body = signUpBody("홍길동", "hong123", null);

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
