package com.example.myProject.legacy;

import com.example.myProject.domain.member.Member;
import com.example.myProject.domain.member.dto.MemberCreateDto;
import com.example.myProject.domain.member.MemberRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * README.md "주요 API"의 회원가입 API 명세에 대한 MockMvc 기반 테스트.
 * /api/auth/signup은 SecurityConfig에서 permitAll이므로 인증 없이 호출합니다.
 */
@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@Transactional
@DisplayName("회원가입 API 테스트")
class MemberApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    @DisplayName("POST /api/auth/signup - 회원가입 성공 시 비밀번호가 암호화되어 저장됨")
    void signUp() throws Exception {
        MemberCreateDto dto = new MemberCreateDto("홍길동", "hong123", "P@ssw0rd!");

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(content().string("회원가입 성공"));

        Member saved = memberRepository.findByUsername("hong123").orElseThrow();
        assertEquals("홍길동", saved.getName());
        assertTrue(passwordEncoder.matches("P@ssw0rd!", saved.getPassword()));
    }
}
