package com.example.myProject.domain.member;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final MemberRepository memberRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Spring Security가 폼에서 가로챈 'username'을 매개변수로 바인딩.
        return memberRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("존재하지 않는 사용자입니다."));
    }
}

/*
 * [Client] (아이디/비밀번호를 담아 로그인 요청 전송)
 *    │
 *    ▼
 * ┌────────────────────────────────────────────────────────┐
 * │  Tomcat (WAS) / Filter Chain (필터 계층)
 * │
 * │  1. SecurityFilterChain 진입
 * │     │
 * │     ▼
 * │  2. UsernamePasswordAuthenticationFilter 가동 👮
 * │     │
 * │     ▼
 * │  3. 🌟 CustomUserDetailsService.loadUserByUsername() 🌟
 * │     │  (여기서 DB 조회 및 비밀번호 검증이 '전부' 끝남!)
 * │     │
 * │     ├─► 인증 실패 ──► 로그인 실패 필터로 튕겨나감 (끝!)
 * │     └─► 인증 성공 ──► SecurityContext에 인증 객체 저장
 * └────────────────────────────────────────────────────────┘
 *    │
 *    ▼ (인증이 완료된 안전한 상태로 통과!)
 * ┌────────────────────────────────────────────────────────┐
 * │  Spring MVC / Interceptor & Controller Layer
 * │
 * │  4. DispatcherServlet (스프링의 중심 컨트롤러)
 * │     │
 * │     ▼
 * │  5. 🎯 BoardController / LoginController (우리 코드)
 * │        (컨트롤러에 도달했을 땐 이미 로그인 상황 종료!)
 * └────────────────────────────────────────────────────────┘
 */