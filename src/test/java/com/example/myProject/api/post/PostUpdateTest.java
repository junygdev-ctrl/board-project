package com.example.myProject.api.post;

import com.example.myProject.domain.auth.RefreshRepository;
import com.example.myProject.domain.global.config.JWTUtil;
import com.example.myProject.domain.global.config.SecurityConfig;
import com.example.myProject.domain.member.Member;
import com.example.myProject.domain.member.UserRole;
import com.example.myProject.domain.post.PostController;
import com.example.myProject.domain.post.PostService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// 게시글 수정 API(PUT)의 요청 유효성 검사(400)를 검증
// 보안 필터 체인이 동작하도록 SecurityConfig를 가져오고, 서비스 계층은 Mock으로 대체
@WebMvcTest(PostController.class)
@Import(SecurityConfig.class)
class PostUpdateTest {

    private static final String POST_URL = "/api/posts/1";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PostService postService;

    // SecurityConfig 생성에 필요한 의존성
    @MockitoBean
    private JWTUtil jwtUtil;

    @MockitoBean
    private RefreshRepository refreshRepository;

    @MockitoBean
    private AuthenticationManager authenticationManager;

    // JWTFilter가 하는 일(Member를 principal로 SecurityContext에 저장)을 테스트에서 직접 흉내 냄
    // @AuthenticationPrincipal Member member 파라미터에 이 객체가 주입됨
    private RequestPostProcessor loginAs(Long memberId) {
        Member member = Member.builder()
                .id(memberId)
                .name("테스터")
                .username("tester")
                .password("N/A")
                .role(UserRole.USER)
                .build();
        return authentication(new UsernamePasswordAuthenticationToken(member, null, member.getAuthorities()));
    }

    @ParameterizedTest(name = "[{index}] 제목이 \"{0}\"이면 400을 반환한다")
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    @DisplayName("수정 시 제목이 비어 있거나 공백 뿐이면 400 Bad Request와 메시지를 반환하고 서비스는 호출되지 않는다")
    void update_titleIsBlank_returnsBadRequest(String blankTitle) throws Exception {
        // given
        String body = updateBody(blankTitle, "수정 내용");

        // when & then
        mockMvc.perform(put(POST_URL)
                        .with(loginAs(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("제목은 필수입니다."));

        verifyNoInteractions(postService); // 검증은 컨트롤러 메서드 진입 전에 실패하므로 서비스는 호출되지 않아야 함
    }

    @Test
    @DisplayName("수정 시 제목이 100자를 초과하면 400 Bad Request와 메시지를 반환하고 서비스는 호출되지 않는다")
    void update_titleTooLong_returnsBadRequest() throws Exception {
        // given
        String body = updateBody("a".repeat(101), "수정 내용");

        // when & then
        mockMvc.perform(put(POST_URL)
                        .with(loginAs(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("제목은 100자 이내여야 합니다."));

        verifyNoInteractions(postService);
    }

    @ParameterizedTest(name = "[{index}] 본문이 \"{0}\"이면 400을 반환한다")
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    @DisplayName("수정 시 본문이 비어 있거나 공백 뿐이면 400 Bad Request와 메시지를 반환하고 서비스는 호출되지 않는다")
    void update_contentIsBlank_returnsBadRequest(String blankContent) throws Exception {
        // given
        String body = updateBody("수정 제목", blankContent);

        // when & then
        mockMvc.perform(put(POST_URL)
                        .with(loginAs(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("내용은 필수입니다."));

        verifyNoInteractions(postService);
    }

    @Test
    @DisplayName("수정 시 본문이 10,000자를 초과하면 400 Bad Request와 메시지를 반환하고 서비스는 호출되지 않는다")
    void update_contentTooLong_returnsBadRequest() throws Exception {
        // given
        String body = updateBody("수정 제목", "가".repeat(10_001));

        // when & then
        mockMvc.perform(put(POST_URL)
                        .with(loginAs(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("내용은 10,000자 이내여야 합니다."));

        verifyNoInteractions(postService);
    }

    @Test
    @DisplayName("수정 시 본문이 정확히 10,000자이면 200 OK를 반환한다")
    void update_contentAtMaxLength_returnsOk() throws Exception {
        // given
        String body = updateBody("수정 제목", "가".repeat(10_000));

        // when & then
        mockMvc.perform(put(POST_URL)
                        .with(loginAs(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());
    }

    private String updateBody(String title, String content) {
        return """
                {
                  "title": %s,
                  "content": %s
                }
                """.formatted(toJsonValue(title), toJsonValue(content));
    }

    private String toJsonValue(String value) {
        return value == null ? "null" : "\"" + value + "\"";
    }
}
