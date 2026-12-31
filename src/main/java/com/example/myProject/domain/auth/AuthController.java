package com.example.myProject.domain.auth;

import com.example.myProject.domain.global.config.JwtConstants;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Value("${app.cookie.secure:false}")
    private boolean cookieSecure;

    @PostMapping("/api/auth/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request, HttpServletResponse response) {
        String refresh = extractRefreshFromCookie(request);
        authService.deleteRefresh(refresh);

        Cookie cookie = createRefreshCookie(null);
        cookie.setMaxAge(0);

        response.addCookie(cookie);

        return ResponseEntity.ok().build();
    }

    @PostMapping("/api/auth/reissue")
    public ResponseEntity<Void> reissue(HttpServletRequest request, HttpServletResponse response) {
        String refresh = extractRefreshFromCookie(request);

        // 검증(만료·위변조·DB 존재 여부), 두 토큰 재발급, refresh 교체는 서비스에 위임
        ReissuedTokens tokens = authService.reissueTokens(refresh);

        response.addHeader("Authorization", "Bearer " + tokens.access());
        response.addCookie(createRefreshCookie(tokens.refresh()));
        return ResponseEntity.ok().build();
    }

    private String extractRefreshFromCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) return null;

        for (Cookie cookie : cookies) {
            if ("refresh".equals(cookie.getName())) return cookie.getValue();
        }
        return null;
    }

    // refresh 쿠키 생성
    // 로그인 시 발급된 쿠키의 기본 path(/api/auth)와 같아야 덮어쓰기가 되어 쿠키가 중복되지 않음
    private Cookie createRefreshCookie(String value) {
        Cookie cookie = new Cookie("refresh", value);
        cookie.setMaxAge((int) (JwtConstants.REFRESH_EXPIRED_MS / 1000));
        cookie.setHttpOnly(true);   // JS가 쿠키를 읽어들이지 못하도록 설정
        cookie.setPath("/api/auth");
        cookie.setSecure(cookieSecure); // HTTPS 요청에만 쿠키를 전송
        return cookie;
    }
}
