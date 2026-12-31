package com.example.myProject.domain.auth;

import com.example.myProject.domain.auth.exception.InvalidRefreshTokenException;
import com.example.myProject.domain.global.config.JWTUtil;
import com.example.myProject.domain.global.config.JwtConstants;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final JWTUtil jwtUtil;
    private final RefreshRepository refreshRepository;

    @Transactional
    public void deleteRefresh(String refresh) {
        refreshRepository.deleteByRefresh(refresh);
    }

    @Transactional
    public ReissuedTokens reissueTokens(String refresh) {
        if (refresh == null || refresh.isBlank()) {
            throw new InvalidRefreshTokenException("refresh 토큰이 없습니다.");
        }

        Claims claims;
        try {
            claims = jwtUtil.getClaims(refresh);

        } catch (ExpiredJwtException e) { // 구체적인 예외(만료)를 먼저 catch
            throw new InvalidRefreshTokenException("refresh 토큰이 만료되었습니다.");

        } catch (JwtException | IllegalArgumentException e) { // 서명 불일치, 형식 오류 등 위변조
            throw new InvalidRefreshTokenException("유효하지 않은 refresh 토큰입니다.");

        }

        // 기존 refresh를 삭제하고, 삭제된 행이 없으면 이미 사용된 토큰으로 판단
        int delete = refreshRepository.deleteByRefresh(refresh);

        if (delete == 0) {
            throw new InvalidRefreshTokenException("유효하지 않은 refresh 토큰입니다.");
        }

        Long id = Long.valueOf(claims.get("id", String.class));
        String name = claims.get("name", String.class);
        String username = claims.get("username", String.class);
        String role = claims.get("role", String.class);

        String newAccess = jwtUtil.createJwt("access", id, name, username, role, JwtConstants.ACCESS_EXPIRED_MS);
        String newRefresh = jwtUtil.createJwt("refresh", id, name, username, role, JwtConstants.REFRESH_EXPIRED_MS);

        // Rotation: 기존 refresh는 이전에 삭제함. 새로운 refresh 저장 (옛 토큰 재사용 차단)
        saveRefresh(name, username, newRefresh);

        return new ReissuedTokens(newAccess, newRefresh);
    }

    private void saveRefresh(String name, String username, String refresh) {
        RefreshEntity refreshEntity = new RefreshEntity();
        refreshEntity.setName(name);
        refreshEntity.setUsername(username);
        refreshEntity.setRefresh(refresh);
        refreshEntity.setExpiration(new Date(System.currentTimeMillis() + JwtConstants.REFRESH_EXPIRED_MS));

        refreshRepository.save(refreshEntity);
    }
}
