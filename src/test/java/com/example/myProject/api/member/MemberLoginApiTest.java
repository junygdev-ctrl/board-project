package com.example.myProject.api.member;

import com.example.myProject.domain.auth.RefreshRepository;
import com.example.myProject.domain.global.config.JWTUtil;
import com.example.myProject.domain.global.config.SecurityConfig;
import com.example.myProject.domain.member.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.stream.Stream;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// LoginFilter는 SecurityConfig에서 new로 등록되므로, 필터 체인이 동작하도록 SecurityConfig를 가져온다.
@WebMvcTest(MemberController.class)
@Import(SecurityConfig.class)
class MemberLoginApiTest {

    private static final String LOGIN_URL = "/api/auth/login";

    private static final String REQUEST_BODY = """
            {
              "username": "testuser",
              "password": "testpassword"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    // DB 없이 인증 결과를 직접 정하기 위해 Mock으로 대체한다.
    @MockitoBean
    private AuthenticationManager authenticationManager;

    @MockitoBean
    private RefreshRepository refreshRepository;

    @MockitoBean
    private JWTUtil jwtUtil;

    // MemberController 생성에 필요한 의존성
    @MockitoBean
    private MemberService memberService;

    @Test
    @DisplayName("로그인에 성공하면 200 OK를 반환한다")
    void login_success_returnsOk() throws Exception {
        // given: 인증 성공 시 필터는 principal을 Member로 캐스팅하고 권한을 꺼내 쓴다
        Member member = new Member("홍길동", "testuser", "testpassword", UserRole.USER);
        given(authenticationManager.authenticate(any()))
                .willReturn(new UsernamePasswordAuthenticationToken(member, null, member.getAuthorities()));
        given(jwtUtil.createJwt(any(), any(), any(), any(), any(), any())).willReturn("test-token");

        // when & then
        mockMvc.perform(post(LOGIN_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_BODY))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("아이디 혹은 패스워드 불일치 시 401 Unauthorized를 반환한다")
    void login_failure_return_unauthorized() throws Exception {
        // 운영에서 AuthenticationManager가 실제로 던지는 예외 타입(AuthenticationException 계열)을 사용한다
        doThrow(new BadCredentialsException("Bad credentials"))
                .when(authenticationManager).authenticate(any());

        mockMvc.perform(post(LOGIN_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(REQUEST_BODY))
                .andExpect(status().isUnauthorized());

    }

    // @NotBlank 위반 케이스 목록 (이름, 요청 본문)
    static Stream<Arguments> blankCredentialBodies() {
        return Stream.of(
                Arguments.of("username 빈 문자열", """
                        {"username": "", "password": "testpassword"}
                        """),
                Arguments.of("username 공백만", """
                        {"username": "   ", "password": "testpassword"}
                        """),
                Arguments.of("username null", """
                        {"username": null, "password": "testpassword"}
                        """),
                Arguments.of("username 누락", """
                        {"password": "testpassword"}
                        """),
                Arguments.of("password 빈 문자열", """
                        {"username": "testuser", "password": ""}
                        """),
                Arguments.of("password 공백만", """
                        {"username": "testuser", "password": "   "}
                        """),
                Arguments.of("password null", """
                        {"username": "testuser", "password": null}
                        """),
                Arguments.of("password 누락", """
                        {"username": "testuser"}
                        """),
                Arguments.of("둘 다 빈 문자열", """
                        {"username": "", "password": ""}
                        """),
                Arguments.of("둘 다 누락", "{}")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("blankCredentialBodies")
    @DisplayName("아이디 혹은 패스워드가 공백이면 400 Bad Request를 반환한다")
    void login_blank_credentials_return_badRequest(String caseName, String body) throws Exception {
        mockMvc.perform(post(LOGIN_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());

        // 검증 단계에서 걸러졌으므로 실제 인증은 시도되지 않아야 함.
        verify(authenticationManager, never()).authenticate(any());
    }
}
