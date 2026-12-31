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

@SpringBootTest(properties = "app.cookie.secure=true")
@AutoConfigureMockMvc
@Transactional
class CookieSecureApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    @DisplayName("설정을 켜면 로그인·재발급·로그아웃의 refresh 쿠키에 Secure가 붙는다")
    void refreshCookie_isSecure() throws Exception {
        memberRepository.save(new Member(
                "tester", "securetester", passwordEncoder.encode("password1234!"), UserRole.USER));

        Cookie refresh = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "securetester", "password": "password1234!"}
                                """))
                .andExpect(status().isOk())
                .andExpect(cookie().secure("refresh", true))
                .andReturn()
                .getResponse()
                .getCookie("refresh");

        Cookie reissued = mockMvc.perform(post("/api/auth/reissue").cookie(refresh))
                .andExpect(status().isOk())
                .andExpect(cookie().secure("refresh", true))
                .andReturn()
                .getResponse()
                .getCookie("refresh");

        mockMvc.perform(post("/api/auth/logout").cookie(reissued))
                .andExpect(status().isOk())
                .andExpect(cookie().secure("refresh", true));
    }
}
