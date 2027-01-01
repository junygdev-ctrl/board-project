package com.example.myProject.api.post;

import com.example.myProject.domain.member.Member;
import com.example.myProject.domain.member.MemberRepository;
import com.example.myProject.domain.member.UserRole;
import com.example.myProject.domain.post.Post;
import com.example.myProject.domain.post.PostRepository;
import com.jayway.jsonpath.JsonPath;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// 게시글 작성일·수정일이 자동으로 기록되고 API 응답에 포함되는지 검증
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PostTimestampApiTest {

    private static final String OLD_TIME = "2020-01-01T00:00:00";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate; // SQL을 직접 실행하는 Spring 도구. JPA를 거치지 않아 Auditing이 동작하지 않음

    @Autowired
    private EntityManager em; // 영속성 컨텍스트를 관리하는 JPA 객체. Repository도 내부에서 사용

    private Member writer;
    private Long postId;

    @BeforeEach
    void setUp() {
        writer = memberRepository.save(new Member("홍길동", "time-writer", "password", UserRole.USER));
        postId = postRepository.save(new Post(writer, "제목", "내용")).getId();
        flushAndClear();
    }

    @Test
    @DisplayName("글을 작성하면 작성일과 수정일이 같은 시각으로 기록된다")
    void create_recordsSameCreatedAtAndUpdatedAt() throws Exception {
        String body = getDetail();

        String createdAt = JsonPath.read(body, "$.createdAt"); // JSON 문자열에서 경로에 해당하는 값을 추출. $는 JSON 전체
        String updatedAt = JsonPath.read(body, "$.updatedAt");

        assertThat(createdAt).isNotBlank();
        assertThat(updatedAt).isEqualTo(createdAt);
    }

    @Test
    @DisplayName("글을 수정하면 작성일은 그대로이고 수정일만 바뀐다")
    void update_changesOnlyUpdatedAt() throws Exception {
        // given: 시간 차이를 확실히 만들기 위해, 두 시각을 과거로 변경
        // update(SQL, 값...): ? 자리에 값을 순서대로 넣어 실행. updatable = false인 작성일도 변경 가능
        jdbcTemplate.update("update post set created_at = ?, updated_at = ? where id = ?",
                OLD_TIME, OLD_TIME, postId);

        // when
        mockMvc.perform(put("/api/posts/" + postId)
                        .with(user(writer))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "수정 제목", "content": "수정 내용"}
                                """))
                .andExpect(status().isOk());
        flushAndClear();

        // then
        String body = getDetail();
        assertThat(JsonPath.<String>read(body, "$.title")).isEqualTo("수정 제목");
        assertThat(JsonPath.<String>read(body, "$.createdAt")).isEqualTo(OLD_TIME);
        assertThat(JsonPath.<String>read(body, "$.updatedAt")).isGreaterThan(OLD_TIME); // 문자열 비교. 이 날짜 형식은 사전순이 곧 시간순
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @ValueSource(strings = {"/api/posts", "/api/posts/my"})
    @DisplayName("전체 목록과 내 게시글 목록 응답에 작성일이 포함된다")
    void list_containsCreatedAt(String url) throws Exception {
        mockMvc.perform(get(url).with(user(writer)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].createdAt").isNotEmpty());
    }

    private String getDetail() throws Exception {
        return mockMvc.perform(get("/api/posts/" + postId).with(user(writer)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString(); // 응답 본문을 문자열로 반환. JsonPath.read의 입력으로 사용
    }

    // 변경 내용을 DB에 반영하고 영속성 컨텍스트를 비워, 다음 조회가 DB 값을 읽게 하는 메서드
    // "쌓인 변경을 DB에 보내고, 기억해 둔 객체는 잊어 달라"의 의미.
    private void flushAndClear() {
        em.flush(); // 쌓인 변경을 SQL로 DB에 전송 (커밋은 아님). 이때 Auditing이 수정일을 채움
        em.clear(); // 영속성 컨텍스트(1차 캐시)를 비움. 다음 조회는 DB에서 새로 읽음
    }
}
