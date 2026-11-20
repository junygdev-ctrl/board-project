package com.example.myProject.legacy;

import com.example.myProject.domain.member.Member;
import com.example.myProject.domain.member.MemberRepository;
import com.example.myProject.domain.member.UserRole;
import com.example.myProject.domain.post.Post;
import com.example.myProject.domain.post.PostRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * README.md "주요 API"의 게시글(Post) CRUD API 명세에 대한 MockMvc 기반 테스트.
 * JWTFilter/LoginFilter는 인증 발급 자체의 관심사이므로, addFilters=false로 비활성화하고
 * SecurityContext에 인증된 Member를 직접 주입해 컨트롤러 + 서비스 로직만 검증합니다.
 */
@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@Transactional
@DisplayName("게시글 CRUD API 테스트")
class PostApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private MemberRepository memberRepository;

    private Member owner;

    @BeforeEach
    void setUp() {
        owner = memberRepository.saveAndFlush(new Member("작성자", "owner", "password", UserRole.USER));
    }

    @Test
    @DisplayName("GET /api/posts/{id} - 단건 조회 성공")
    void findById() throws Exception {
        Post saved = postRepository.save(new Post(owner, "제목", "내용"));

        mockMvc.perform(get("/api/posts/{id}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(saved.getId()))
                .andExpect(jsonPath("$.title").value("제목"))
                .andExpect(jsonPath("$.content").value("내용"))
                .andExpect(jsonPath("$.name").value("작성자"));
    }

    @Test
    @DisplayName("GET /api/posts/{id} - 존재하지 않는 게시글 조회 시 예외 응답")
    void findById_notFound() throws Exception {
        mockMvc.perform(get("/api/posts/{id}", 999_999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("게시글이 없습니다."));
    }
}
