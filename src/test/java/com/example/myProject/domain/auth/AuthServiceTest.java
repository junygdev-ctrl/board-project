package com.example.myProject.domain.auth;

import com.example.myProject.domain.auth.exception.InvalidRefreshTokenException;
import com.example.myProject.domain.global.config.JWTUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// AuthService만 격리해서 검증하는 단위 테스트. DB 없이 RefreshRepository만 Mock으로 대체한다.
// JWTUtil은 만료·위변조 예외를 실제 jjwt가 던지도록 진짜 객체를 사용한다.
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private RefreshRepository refreshRepository;

    private JWTUtil jwtUtil;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        jwtUtil = new JWTUtil("test-secret-key-test-secret-key-1234");
        authService = new AuthService(jwtUtil, refreshRepository);
    }

    private String createRefresh(long expiredMs) {
        return jwtUtil.createJwt("refresh", 1L, "홍길동", "hong123", "USER", expiredMs);
    }

    @Test
    @DisplayName("refresh가 null이면 InvalidRefreshTokenException이 발생한다")
    void reissue_nullRefresh_throwsException() {
        assertThatThrownBy(() -> authService.reissueTokens(null))
                .isInstanceOf(InvalidRefreshTokenException.class);
    }

    @Test
    @DisplayName("만료된 refresh이면 InvalidRefreshTokenException이 발생한다")
    void reissue_expiredRefresh_throwsException() {
        String expired = createRefresh(-1000L); // 이미 만료된 시각

        assertThatThrownBy(() -> authService.reissueTokens(expired))
                .isInstanceOf(InvalidRefreshTokenException.class)
                .hasMessageContaining("만료");
    }

    @Test
    @DisplayName("DB에 없는 refresh이면 InvalidRefreshTokenException이 발생하고 저장·삭제는 일어나지 않는다")
    void reissue_refreshNotInDb_throwsException() {
        String refresh = createRefresh(60_000L);
        when(refreshRepository.existsByRefresh(refresh)).thenReturn(false);

        assertThatThrownBy(() -> authService.reissueTokens(refresh))
                .isInstanceOf(InvalidRefreshTokenException.class);

        verify(refreshRepository, never()).deleteByRefresh(any());
        verify(refreshRepository, never()).save(any());
    }

    @Test
    @DisplayName("정상 refresh이면 새 토큰 쌍을 반환하고, 기존 refresh를 삭제한 뒤 새 refresh를 저장한다")
    void reissue_validRefresh_rotatesTokens() {
        String refresh = createRefresh(60_000L);
        when(refreshRepository.existsByRefresh(refresh)).thenReturn(true);

        ReissuedTokens tokens = authService.reissueTokens(refresh);

        assertThat(tokens.access()).isNotBlank();
        assertThat(tokens.refresh()).isNotBlank();
        verify(refreshRepository).deleteByRefresh(refresh);
        verify(refreshRepository).save(any(RefreshEntity.class));
    }
}
