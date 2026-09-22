package com.example.myProject.domain.member;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final MemberRepository memberRepository;

    // username을 이용해 사용자 정보를 조회
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<Member> userOptional = memberRepository.findByUsername(username);

        // 사용자가 존재하지 않을 경우 예외 throw
        return userOptional.orElseThrow(() -> {
            log.warn("사용자를 찾을 수 없습니다: username={}", username);
            return new UsernameNotFoundException("사용자를 찾을 수 없습니다: " + username);
        });
        // Member가 UserDetails를 직접 구현하고 있어 별도의 래퍼 클래스 없이 그대로 반환합니다.
    }
}

/*
 * [Client] (아이디/비밀번호를 담아 로그인 요청 전송)
 *    │
 *    ▼
 * ┌────────────────────────────────────────────────────────┐
 * │  LoginFilter (우리가 만든 커스텀 필터, "/api/auth/login" POST만 처리)
 * │
 * │  1. authenticationManager.authenticate(username, password) 호출
 * │     │
 * │     ▼
 * │  2. CustomUserDetailsService.loadUserByUsername()
 * │     │  (DB에서 회원 조회 + 비밀번호 일치 여부 검증)
 * │     │
 * │     ├─► 인증 실패 ──► LoginFilter가 401 응답 반환 (끝!)
 * │     └─► 인증 성공 ──► LoginFilter가 JWT를 발급해 응답 헤더로 반환 (끝!)
 * └────────────────────────────────────────────────────────┘
 *
 * (이후 요청부터는) 클라이언트가 Authorization 헤더에 JWT를 담아 요청 →
 * JWTFilter가 토큰을 검증하고 SecurityContext에 인증 정보를 채워 넣은 뒤 컨트롤러로 통과시킵니다.
 */