package com.example.myProject;

import com.example.myProject.domain.member.Member;
import com.example.myProject.domain.member.MemberRepository;
import com.example.myProject.domain.member.UserRole;
import com.example.myProject.domain.post.Post;
import com.example.myProject.domain.post.PostDto;
import com.example.myProject.domain.post.PostRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * docs/API.md 의 게시글(Post) CRUD API 명세에 대한 MockMvc 기반 테스트.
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
    private ObjectMapper objectMapper;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private MemberRepository memberRepository;

    private Member owner;

    @BeforeEach
    void setUp() {
        owner = memberRepository.saveAndFlush(new Member("작성자", "owner", "password", UserRole.USER));
        authenticateAs(owner);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void authenticateAs(Member member) {
        Authentication auth = new UsernamePasswordAuthenticationToken(member, null, member.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @Test
    @DisplayName("POST /api/posts - 게시글 생성 성공")
    void createPost() throws Exception {
        PostDto dto = new PostDto("제목", "내용");

        mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(content().string("게시글 작성 성공"));

        assertEquals(1, postRepository.findAll().size());
        assertEquals("제목", postRepository.findAll().get(0).getTitle());
    }

    @Test
    @DisplayName("POST /api/posts - 제목이 비어있으면 400")
    void createPost_blankTitle_badRequest() throws Exception {
        PostDto dto = new PostDto("", "내용");

        mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/posts - 게시글 목록 조회")
    void listPosts() throws Exception {
        postRepository.save(new Post(owner, "제목1", "내용1"));
        postRepository.save(new Post(owner, "제목2", "내용2"));

        mockMvc.perform(get("/api/posts").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].writerName").value("작성자"));
    }

    @Test
    @DisplayName("GET /api/posts/my - 내 게시글만 조회")
    void listMyPosts() throws Exception {
        Member other = memberRepository.saveAndFlush(new Member("다른 사람", "other", "password", UserRole.USER));
        postRepository.save(new Post(owner, "내 글", "내용"));
        postRepository.save(new Post(other, "남의 글", "내용"));

        mockMvc.perform(get("/api/posts/my").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].title").value("내 글"));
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
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("게시글이 없습니다."));
    }

    @Test
    @DisplayName("PUT /api/posts/{id} - 본인 게시글 수정 성공")
    void updatePost() throws Exception {
        Post saved = postRepository.save(new Post(owner, "원래 제목", "원래 내용"));
        PostDto dto = new PostDto("수정된 제목", "수정된 내용");

        mockMvc.perform(put("/api/posts/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(content().string("게시글 수정 성공"));

        Post updated = postRepository.findById(saved.getId()).orElseThrow();
        assertEquals("수정된 제목", updated.getTitle());
        assertEquals("수정된 내용", updated.getContent());
    }

    @Test
    @DisplayName("PUT /api/posts/{id} - 다른 사용자가 수정 시도하면 예외 응답")
    void updatePost_notOwner() throws Exception {
        Post saved = postRepository.save(new Post(owner, "원래 제목", "원래 내용"));

        Member attacker = memberRepository.saveAndFlush(new Member("공격자", "attacker", "password", UserRole.USER));
        authenticateAs(attacker);

        PostDto dto = new PostDto("해킹된 제목", "해킹된 내용");

        mockMvc.perform(put("/api/posts/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("본인 게시글만 수정할 수 있습니다."));
    }

    @Test
    @DisplayName("DELETE /api/posts/{id} - 본인 게시글 삭제 성공")
    void deletePost() throws Exception {
        Post saved = postRepository.save(new Post(owner, "제목", "내용"));

        mockMvc.perform(delete("/api/posts/{id}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string("게시글 삭제 성공"));

        assertFalse(postRepository.findById(saved.getId()).isPresent());
    }

    @Test
    @DisplayName("DELETE /api/posts/{id} - 다른 사용자가 삭제 시도하면 예외 응답")
    void deletePost_notOwner() throws Exception {
        Post saved = postRepository.save(new Post(owner, "제목", "내용"));

        Member attacker = memberRepository.saveAndFlush(new Member("공격자", "attacker", "password", UserRole.USER));
        authenticateAs(attacker);

        mockMvc.perform(delete("/api/posts/{id}", saved.getId()))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("본인 게시글만 삭제할 수 있습니다."));

        assertEquals(1, postRepository.findAll().size());
    }
}
