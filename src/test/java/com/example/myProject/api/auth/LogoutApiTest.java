package com.example.myProject.api.auth;

import com.example.myProject.domain.member.Member;
import com.example.myProject.domain.member.MemberRepository;
import com.example.myProject.domain.member.UserRole;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class LogoutApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    @DisplayName("로그아웃한 Refresh 토큰으로는 재발급할 수 없다")
    void logout_thenReissueWithSameToken_returnsUnauthorized() throws Exception {
        // given
        Cookie refresh = loginAndGetRefreshCookie();

        // when
        mockMvc.perform(post("/api/auth/logout").cookie(refresh))
                .andExpect(status().isOk());

        // then
        mockMvc.perform(post("/api/auth/reissue").cookie(refresh))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("로그아웃하면 브라우저의 refresh 쿠키를 만료시킨다")
    void logout_expiresRefreshCookie() throws Exception {
        // given
        Cookie refresh = loginAndGetRefreshCookie();

        // when & then
        mockMvc.perform(post("/api/auth/logout").cookie(refresh))
                .andExpect(status().isOk())
                .andExpect(cookie().maxAge("refresh", 0))
                .andExpect(cookie().path("refresh", "/api/auth"))   // 발급 때와 같은 경로여야 덮어쓰기 가능
                .andExpect(cookie().secure("refresh", false));    // 설정이 없으면 HTTP에서도 동작
    }

    @Test
    @DisplayName("refresh 쿠키 없이 로그아웃해도 200을 반환한다")
    void logout_withoutCookie_returnsOk() throws Exception {
        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isOk());
    }

    private Cookie loginAndGetRefreshCookie() throws Exception {
        memberRepository.save(new Member(
                "tester", "logouttester", passwordEncoder.encode("password1234!"), UserRole.USER));

        return mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "logouttester", "password": "password1234!"}
                                """))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getCookie("refresh");
    }
}
