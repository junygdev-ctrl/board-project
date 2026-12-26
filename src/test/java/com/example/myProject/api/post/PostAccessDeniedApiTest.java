package com.example.myProject.api.post;

import com.example.myProject.domain.auth.RefreshRepository;
import com.example.myProject.domain.global.config.JWTUtil;
import com.example.myProject.domain.global.config.SecurityConfig;
import com.example.myProject.domain.member.Member;
import com.example.myProject.domain.member.UserRole;
import com.example.myProject.domain.post.PostController;
import com.example.myProject.domain.post.PostService;
import com.example.myProject.domain.post.exception.PostAccessDeniedException;
import com.example.myProject.domain.post.exception.PostNotFoundException;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// 커밋 707f58b 검증: 예외 타입 -> HTTP 상태코드 매핑(GlobalExceptionHandler)
// 보안 필터 체인이 동작하도록 SecurityConfig를 가져오고, 서비스 계층은 Mock으로 대체
// 수정 API(PUT)의 예외 처리 전반(403 권한 / 400 유효성 검사)을 함께 검증
@WebMvcTest(PostController.class)
@Import(SecurityConfig.class)
class PostAccessDeniedApiTest {

    private static final String POST_URL = "/api/posts/1";

    private static final String UPDATE_BODY = """
            {
              "title": "수정 제목",
              "content": "수정 내용"
            }
            """;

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

    @Test
    @DisplayName("타인 게시글 수정 시 403 Forbidden과 메시지를 반환한다")
    void update_otherMembersPost_returnsForbidden() throws Exception {
        willThrow(new PostAccessDeniedException("본인 게시글만 수정할 수 있습니다."))
                .given(postService).updatePost(anyLong(), any(), anyLong());

        mockMvc.perform(put(POST_URL)
                        .with(loginAs(2L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(UPDATE_BODY))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("본인 게시글만 수정할 수 있습니다."));
    }

    @Test
    @DisplayName("타인 게시글 삭제 시 403 Forbidden과 메시지를 반환한다")
    void delete_otherMembersPost_returnsForbidden() throws Exception {
        willThrow(new PostAccessDeniedException("본인 게시글만 삭제할 수 있습니다."))
                .given(postService).deletePost(anyLong(), anyLong());

        mockMvc.perform(delete(POST_URL)
                        .with(loginAs(2L)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("본인 게시글만 삭제할 수 있습니다."));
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
    @DisplayName("수정 시 제목이 1000자를 초과하면 400 Bad Request와 메시지를 반환하고 서비스는 호출되지 않는다")
    void update_titleTooLong_returnsBadRequest() throws Exception {
        // given
        String body = updateBody("a".repeat(1001), "수정 내용");

        // when & then
        mockMvc.perform(put(POST_URL)
                        .with(loginAs(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("제목은 1000자 이내여야 합니다."));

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
