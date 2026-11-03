package com.example.myProject.domain.global.config;

import com.example.myProject.domain.member.Member;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;
import java.util.Map;
import java.util.Set;

// Spring Security 내장 UsernamePasswordAuthenticationFilter를 상속하여
// form 파라미터 대신 JSON 요청 본문으로 인증을 처리하는 RESTful 로그인 필터
public class LoginFilter extends UsernamePasswordAuthenticationFilter {

    private final Validator validator;
    private final JWTUtil jwtUtil;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String LOGIN_FAIL_BODY = """
        {"status":401, "message":"아이디 및 비밀번호를 다시 확인해주세요."}
        """;

    public LoginFilter(AuthenticationManager authenticationManager, JWTUtil jwtUtil, Validator validator) {
        super(authenticationManager);
        this.jwtUtil = jwtUtil;
        this.validator = validator;
        setFilterProcessesUrl("/api/auth/login");
    }

    // JSON 요청 본문을 담을 간단한 DTO
    @Getter
    private static class LoginDto {
        @NotBlank(message = "아이디를 입력해주세요.")
        private String username;

        @NotBlank(message = "비밀번호를 입력해주세요.")
        private String password;
    }

    // 내장 필터가 호출하는 인증 시도 훅: form 파라미터 대신 JSON 바디를 파싱
    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response) throws AuthenticationException {
        if (request.getContentType() == null || !request.getContentType().startsWith(MediaType.APPLICATION_JSON_VALUE)) {
            throw new AuthenticationServiceException("로그인 요청은 JSON 형식만 지원합니다.");
        }

        try {
            LoginDto loginDto = objectMapper.readValue(request.getInputStream(), LoginDto.class);

            Set<ConstraintViolation<LoginDto>> errors =
                    validator.validate(loginDto);

            if (!errors.isEmpty()) {
                throw new AuthenticationServiceException(
                        "아이디/비밀번호를 입력해 주세요");
            }

            UsernamePasswordAuthenticationToken authRequest =
                    new UsernamePasswordAuthenticationToken(loginDto.getUsername(), loginDto.getPassword());

            return this.getAuthenticationManager().authenticate(authRequest);
        } catch (IOException e) {
            throw new AuthenticationServiceException("로그인 요청 파싱에 실패했습니다.", e);
        }
    }

    // 로그인 성공 시 JWT 토큰 발급 (세션 대신 Authorization 헤더로 응답)
    // 메서드가 종료되면 톰캣으로 거슬러 올라와 response에 담긴 상태 줄, 헤더, 본문을 HTTP 응답 형식으로 만들어 소켓으로 전송.
    @Override
    protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response, FilterChain chain, Authentication authResult) throws IOException, ServletException {
        Member member = (Member) authResult.getPrincipal(); // Authentication의 principal 필드 값을 반환하는 메서드
        String role = authResult.getAuthorities().iterator().next().getAuthority();

        String token = jwtUtil.createJwt(member.getId(), member.getName(), member.getUsername(), role, 60 * 60 * 1000L); // 1시간 유효 토큰 생성
        response.addHeader("Authorization", "Bearer " + token); // JWT를 Authorization 헤더에 추가
        response.setStatus(HttpServletResponse.SC_OK);
    }

    // 로그인 실패 시 401 응답 반환
    @Override
    protected void unsuccessfulAuthentication(HttpServletRequest request, HttpServletResponse response, AuthenticationException failed) throws IOException, ServletException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401 Unauthorized 응답
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");


        response.getWriter().write(LOGIN_FAIL_BODY);
    }
}