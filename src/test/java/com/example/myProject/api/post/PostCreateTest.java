package com.example.myProject.api.post;

import com.example.myProject.domain.post.PostService;
import com.example.myProject.domain.post.PostController;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PostController.class)
@AutoConfigureMockMvc(addFilters = false)
public class PostCreateTest {
    private static final String POST_CREATE_URL = "/api/posts";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PostService postService;

    @Test
    @DisplayName("제목이 100자를 초과하면 400 Bad Request를 반환하고 서비스는 호출되지 않는다")
    void create_post_titleTooLong_returnsBadRequest() throws Exception {

        // given:
        String body = postCreateBody("a".repeat(101), "testContent");

        // when & then
        mockMvc.perform(post(POST_CREATE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(postService);
    }

    @ParameterizedTest(name = "[{index}] 제목이 \"{0}\"이면 400을 반환한다")
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    @DisplayName("제목이 비어 있거나 공백 뿐이면 400 Bad Request를 반환하고 서비스는 호출되지 않는다")
    void create_post_title_isBlank_returnsBadRequest(String blankTitle) throws Exception {
        // given
        String body = postCreateBody(blankTitle, "testContent");

        // when & then
        mockMvc.perform(post(POST_CREATE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(postService);
    }

    @ParameterizedTest(name = "[{index}] 본문이 \"{0}\"이면 400을 반환한다")
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    @DisplayName("본문이 비어 있거나 공백 뿐이면 400 Bad Request를 반환하고 서비스는 호출되지 않는다")
    void create_post_content_isBlank_returnsBadRequest(String blankContent) throws Exception {
        // given
        String body = postCreateBody("testTitle", blankContent);

        // when & then
        mockMvc.perform(post(POST_CREATE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(postService);
    }

    @Test
    @DisplayName("본문이 10,000자를 초과하면 400 Bad Request와 메시지를 반환하고 서비스는 호출되지 않는다")
    void create_post_contentTooLong_returnsBadRequest() throws Exception {
        // given
        String body = postCreateBody("testTitle", "가".repeat(10_001));

        // when & then
        mockMvc.perform(post(POST_CREATE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("내용은 10,000자 이내여야 합니다."));

        verifyNoInteractions(postService);
    }

    private String postCreateBody(String title, String content) {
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
