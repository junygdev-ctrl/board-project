package com.example.myProject.domain.global.config;

import com.example.myProject.domain.auth.RefreshEntity;
import com.example.myProject.domain.auth.RefreshRepository;
import com.example.myProject.domain.member.Member;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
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
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.Set;

// Spring Security 내장 UsernamePasswordAuthenticationFilter를 상속하여
// form 파라미터 대신 JSON 요청 본문으로 인증을 처리하는 RESTful 로그인 필터
public class LoginFilter extends UsernamePasswordAuthenticationFilter {

    private final Validator validator;
    private final JWTUtil jwtUtil;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final RefreshRepository refreshRepository;
    private final boolean cookieSecure;

    private static final String LOGIN_FAIL_BODY = """
            {"status":401, "message":"아이디 및 비밀번호를 다시 확인해주세요."}
            """;

    public LoginFilter(AuthenticationManager authenticationManager, JWTUtil jwtUtil, Validator validator, RefreshRepository refreshRepository, boolean cookieSecure) {
        super(authenticationManager);
        this.jwtUtil = jwtUtil;
        this.validator = validator;
        this.refreshRepository = refreshRepository;
        this.cookieSecure = cookieSecure;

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

    // 로그인 요청 값이 검증 규칙을 어겼을 때 던지는 예외
    private static class InvalidLoginRequestException extends AuthenticationException {
        InvalidLoginRequestException(String message) {
            super(message);
        }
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
                throw new InvalidLoginRequestException(
                        errors.iterator().next().getMessage());
            }

            UsernamePasswordAuthenticationToken authRequest =
                    new UsernamePasswordAuthenticationToken(loginDto.getUsername(), loginDto.getPassword());

            return this.getAuthenticationManager().authenticate(authRequest);
        } catch (IOException e) {
            throw new AuthenticationServiceException("로그인 요청 파싱에 실패했습니다.", e);
        }
    }

    @Override
    protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response, FilterChain chain, Authentication authResult) throws IOException, ServletException {
        Member member = (Member) authResult.getPrincipal(); // Authentication의 principal 필드 값을 반환하는 메서드
        String role = authResult.getAuthorities().iterator().next().getAuthority();

        String jwtToken = jwtUtil.createJwt("access", member.getId(), member.getName(), member.getUsername(), role, JwtConstants.ACCESS_EXPIRED_MS);
        String refreshToken = jwtUtil.createJwt("refresh", member.getId(), member.getName(), member.getUsername(), role, JwtConstants.REFRESH_EXPIRED_MS);

        addRefresh(member.getName(), member.getUsername(), refreshToken);

        // 메서드가 종료되면 톰캣으로 거슬러 올라와 response에 담긴 상태 줄, 헤더, 본문을 HTTP 응답 형식으로 만들어 소켓으로 전송.
        response.addHeader("Authorization", "Bearer " + jwtToken);
        response.addCookie(createCookie("refresh", refreshToken));
        response.setStatus(HttpServletResponse.SC_OK);
    }

    protected void addRefresh(String name, String username, String refresh) {
        Date expiredAt = new Date(
                System.currentTimeMillis()
                        + JwtConstants.REFRESH_EXPIRED_MS);

        RefreshEntity refreshEntity = new RefreshEntity();
        refreshEntity.setName(name);
        refreshEntity.setUsername(username);
        refreshEntity.setRefresh(refresh);
        refreshEntity.setExpiration(expiredAt);

        refreshRepository.save(refreshEntity);
    }

    @Override
    protected void unsuccessfulAuthentication(HttpServletRequest request, HttpServletResponse response, AuthenticationException failed) throws IOException {
        // 입력값 검증 실패는 인증 실패(401)가 아닌 잘못된 요청(400)으로 응답
        if (failed instanceof InvalidLoginRequestException) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            objectMapper.writeValue(response.getWriter(),
                    Map.of("message", failed.getMessage()));
            return;
        }

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401 Unauthorized 응답
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");


        response.getWriter().write(LOGIN_FAIL_BODY);
    }

    Cookie createCookie(String key, String value) {
        Cookie cookie = new Cookie(key, value);

        cookie.setMaxAge(
                (int) (JwtConstants.REFRESH_EXPIRED_MS / 1000));
        cookie.setHttpOnly(true);   // JS가 쿠키를 읽어들이지 못하도록 설정
        cookie.setSecure(cookieSecure); // HTTPS 요청에만 쿠키를 전송

        return cookie;
    }
}