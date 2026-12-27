package com.example.myProject.domain.global.config;

import com.example.myProject.domain.member.Member;
import com.example.myProject.domain.member.UserRole;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@RequiredArgsConstructor
public class JWTFilter extends OncePerRequestFilter {

    private final JWTUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        // Authorization 헤더에서 JWT 토큰 추출
        String authorizationHeader = request.getHeader("Authorization");

        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // "Bearer " 이후의 토큰 값만 추출
        String token = authorizationHeader.substring(7);

        Claims claims;

        try {
            claims = jwtUtil.getClaims(token);

        } catch (ExpiredJwtException e) { // JWT 만료 여부 검증
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED,
                    "JWT 토큰이 만료되었습니다.");
            return;

            // ExpiredJwtException은 JwtException의 하위 클래스이므로 catch 순서를 중시. (구체적인 예외를 먼저)
        } catch (JwtException
                 | IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED,
                    "유효하지 않은 JWT 토큰입니다.");
            return;

        }

        if (!"access".equals(claims.get("category", String.class))) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "유효하지 않은 JWT 토큰입니다.");
            return;
        }

        // JWT에서 사용자 정보 추출
        Long id = Long.valueOf(claims.get("id", String.class));
        String name = claims.get("name", String.class);
        String username = claims.get("username", String.class);
        UserRole role = UserRole.valueOf(claims.get("role", String.class));

        // 인증 객체 생성
        Member user = Member.builder()
                .id(id)
                .name(name)
                .username(username)
                .password("N/A") // 비밀번호는 JWT 기반 인증이므로 사용하지 않음
                .role(role)
                .build();

        Authentication authToken = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());

        // SecurityContext에 인증 정보 저장 (STATLESS 모드이므로 요청 종료 시 소멸)
        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            SecurityContextHolder.getContext().setAuthentication(authToken);
        }

        filterChain.doFilter(request, response);
    }
}