package com.example.myProject.api.security;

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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RefreshTokenAsAccessTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    @DisplayName("Refresh 토큰을 Access 토큰처럼 사용하면 401을 반환한다")
    void refreshTokenAsAccessToken_returnsUnauthorized() throws Exception {
        // given
        memberRepository.save(new Member(
                "tester", "tokentester", passwordEncoder.encode("password1234!"), UserRole.USER));

        Cookie refresh = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "tokentester", "password": "password1234!"}
                                """))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getCookie("refresh");

        // when & then
        mockMvc.perform(get("/api/posts")
                        .header("Authorization", "Bearer " + refresh.getValue()))
                .andExpect(status().isUnauthorized());
    }
}
