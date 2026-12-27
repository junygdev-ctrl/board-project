package com.example.myProject.api.security;

import com.example.myProject.domain.global.config.JWTFilter;
import com.example.myProject.domain.global.config.JWTUtil;
import com.example.myProject.domain.member.Member;
import com.example.myProject.domain.member.UserRole;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.SignatureException;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

// JWTFilter 단위 테스트: Spring 컨텍스트 없이 필터 로직만 격리해서 검증
// - jwtUtil.getClaims(token)에서 발생하는 예외가 try-catch에서 잡히는지
// - 정상 토큰일 때 인증 객체(Member)가 SecurityContext에 저장되는지
@ExtendWith(MockitoExtension.class)
class JWTFilterTest {

    private static final String TOKEN = "test-token";

    @Mock
    private JWTUtil jwtUtil;

    @Mock
    private FilterChain filterChain;

    @Mock
    private Claims claims;

    private MockHttpServletRequest request;
    private MockHttpServletResponse response;
    private JWTFilter jwtFilter;

    @BeforeEach
    void setUp() {
        request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + TOKEN);
        response = new MockHttpServletResponse();
        jwtFilter = new JWTFilter(jwtUtil);
    }

    // STATELESS여도 테스트 스레드의 SecurityContext는 남아 있으므로 매번 비움
    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("만료된 토큰이면 401과 만료 메시지를 반환하고 필터 체인을 진행하지 않는다")
    void expiredToken_returnsUnauthorizedWithExpiredMessage() throws Exception {
        given(jwtUtil.getClaims(TOKEN)).willThrow(new ExpiredJwtException(null, null, "expired"));
        // getClaims가 만료 예외를 던지게 해서, 필터의 catch 동작을 확인해 달라는 의미.

        jwtFilter.doFilter(request, response, filterChain);

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getErrorMessage()).isEqualTo("JWT 토큰이 만료되었습니다.");
        verify(filterChain, never()).doFilter(any(), any()); // 다음 필터를 호출하지 않았는지 확인해 달라는 의미.
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    static Stream<Exception> invalidTokenExceptions() {
        return Stream.of(
                new MalformedJwtException("malformed"),
                new SignatureException("signature mismatch"),
                new IllegalArgumentException("empty token")
        );
    }

    @ParameterizedTest(name = "{0} 발생 시 401과 유효하지 않은 토큰 메시지를 반환한다")
    @MethodSource("invalidTokenExceptions") // 위 메서드가 주는 예외마다 테스트를 한 번씩 실행해 달라는 의미.
    void invalidToken_returnsUnauthorizedWithInvalidMessage(Exception exception) throws Exception {
        given(jwtUtil.getClaims(TOKEN)).willThrow(exception);

        jwtFilter.doFilter(request, response, filterChain);
        // 학습 데이터 완료, 학습 그거를 UI로
        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getErrorMessage()).isEqualTo("유효하지 않은 JWT 토큰입니다.");
        verify(filterChain, never()).doFilter(any(), any());
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    @DisplayName("정상 토큰이면 claims로 Member 인증 객체를 만들어 SecurityContext에 저장한다")
    void validToken_setsMemberAuthentication() throws Exception {
        given(jwtUtil.getClaims(TOKEN)).willReturn(claims);
        given(claims.get("category", String.class)).willReturn("access");
        given(claims.get("id", String.class)).willReturn("1");
        given(claims.get("name", String.class)).willReturn("테스터");
        given(claims.get("username", String.class)).willReturn("tester");
        given(claims.get("role", String.class)).willReturn("USER");

        jwtFilter.doFilter(request, response, filterChain);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assertThat(authentication).isNotNull();
        assertThat(authentication.getCredentials()).isNull();
        assertThat(authentication.getAuthorities()).isNotEmpty();

        assertThat(authentication.getPrincipal()).isInstanceOf(Member.class); // 필터가 저장한 principal이 Member
        Member member = (Member) authentication.getPrincipal();
        assertThat(member.getId()).isEqualTo(1L);
        assertThat(member.getName()).isEqualTo("테스터");
        assertThat(member.getUsername()).isEqualTo("tester");
        assertThat(member.getRole()).isEqualTo(UserRole.USER);
        assertThat(member.getPassword()).isEqualTo("N/A");

        verify(filterChain).doFilter(request, response); // 인증 성공 후 다음 필터로 넘어갔는지 확인해 달라는 의미.
    }
}
