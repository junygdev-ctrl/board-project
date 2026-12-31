package com.example.myProject.domain.global.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

@Component
public class JWTUtil {

    private final SecretKey secretKey;

    /**
     * 생성자에서 application.yaml에 저장된 SecretKey 값을 가져와 설정
     */
    public JWTUtil(@Value("${spring.jwt.secret}") String secret) {
        secretKey = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8),
                Jwts.SIG.HS256.key().build()
                        .getAlgorithm());
    }

    public Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseClaimsJws(token)
                .getPayload();
    }

    /**
     * JWT 생성 메서드
     * - 일련번호(jti), id, name, username, role(권한), 만료 시간(expiredMs)을 포함한 JWT 발급
     */
    public String createJwt(String category, Long id, String name, String username, String role, Long expiredMs) {
        return Jwts.builder()
                .id(UUID.randomUUID().toString()) // 토큰마다 다른 일련번호(jti). 같은 초에 발급해도 서로 다른 토큰이 됨
                .claim("category", category)
                .claim("id", String.valueOf(id))
                .claim("name", name)
                .claim("username", username)
                .claim("role", role)
                .issuedAt(new Date(System.currentTimeMillis())) // 발급 시간
                .expiration(new Date(System.currentTimeMillis() + expiredMs)) // 만료 시간
                .signWith(secretKey) // 비밀키를 사용하여 서명
                .compact();
    }
}
