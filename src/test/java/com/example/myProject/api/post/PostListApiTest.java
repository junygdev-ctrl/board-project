package com.example.myProject.api.post;

import com.example.myProject.domain.member.Member;
import com.example.myProject.domain.member.MemberRepository;
import com.example.myProject.domain.member.UserRole;
import com.example.myProject.domain.post.Post;
import com.example.myProject.domain.post.PostRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser // 로그인한 사용자인 것처럼 요청
class PostListApiTest {

    private static final String POST_LIST_URL = "/api/posts";
    private static final String MY_POST_LIST_URL = "/api/posts/my";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private PostRepository postRepository;

    @Test
    @DisplayName("게시글은 최신순으로 10개씩 나뉘어 조회된다")
    void list_paging_returnsTenPerPageInLatestOrder() throws Exception {
        // given: 글 11개
        Member writer = saveMember("홍길동", "list-writer");
        for (int i = 1; i <= 11; i++) {
            savePost(writer, "제목" + i);
        }

        // when & then: 1페이지
        mockMvc.perform(get(POST_LIST_URL).param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(10))
                .andExpect(jsonPath("$.totalElements").value(11))
                .andExpect(jsonPath("$.content[0].id").isNumber())
                .andExpect(jsonPath("$.content[0].title").value("제목11"))
                .andExpect(jsonPath("$.content[0].writerName").value("홍길동"));

        // when & then: 2페이지
        mockMvc.perform(get(POST_LIST_URL).param("page", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].title").value("제목1"));
    }

    @Test
    @DisplayName("검색어가 제목 또는 작성자 이름에 포함된 게시글만 조회된다")
    void list_keyword_matchesTitleOrWriterName() throws Exception {
        // given: 제목 일치 1개, 작성자 이름 일치 1개, 불일치 1개
        Member hong = saveMember("홍길동", "search-hong");
        Member spring = saveMember("스프링", "search-spring");
        savePost(hong, "스프링");
        savePost(spring, "점심 메뉴");
        savePost(hong, "저녁 메뉴");

        // when & then
        mockMvc.perform(get(POST_LIST_URL).param("keyword", "스프링"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].title").value("점심 메뉴"))  // 작성자 이름 일치
                .andExpect(jsonPath("$.content[1].title").value("스프링"));    // 제목 일치
    }

    @Test
    @DisplayName("내 게시글 목록에는 내가 쓴 글만 최신순으로 조회된다")
    void myPosts_returnsOnlyMyPosts() throws Exception {
        // given: 내 글 2개, 남의 글 1개
        Member me = saveMember("홍길동", "my-me");
        Member other = saveMember("김철수", "my-other");
        savePost(me, "내 글1");
        savePost(other, "남의 글");
        savePost(me, "내 글2");

        // when & then
        mockMvc.perform(get(MY_POST_LIST_URL).with(user(me)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].title").value("내 글2"))
                .andExpect(jsonPath("$.content[1].title").value("내 글1"));
    }

    @Test
    @DisplayName("내 게시글을 검색하면 검색어가 일치하는 남의 글은 제외된다")
    void myPosts_keyword_excludesOtherMembersPosts() throws Exception {
        // given: 남의 글은 제목과 작성자 이름 모두 검색어와 일치
        Member me = saveMember("홍길동", "my-search-me");
        Member other = saveMember("스프링", "my-search-other");
        savePost(me, "스프링 공부");
        savePost(me, "저녁 메뉴");
        savePost(other, "스프링 질문");

        // when & then
        mockMvc.perform(get(MY_POST_LIST_URL).with(user(me)).param("keyword", "스프링"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].title").value("스프링 공부"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1"})
    @DisplayName("1보다 작은 페이지를 요청하면 첫 페이지가 조회된다")
    void list_pageLessThanOne_returnsFirstPage(String page) throws Exception {
        // given
        Member writer = saveMember("홍길동", "page-writer");
        savePost(writer, "첫 글");

        // when & then
        mockMvc.perform(get(POST_LIST_URL).param("page", page))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.number").value(0))  // Page 응답의 페이지 번호는 0부터 시작
                .andExpect(jsonPath("$.content[0].title").value("첫 글"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1"})
    @DisplayName("내 게시글 목록도 1보다 작은 페이지를 요청하면 첫 페이지가 조회된다")
    void myPosts_pageLessThanOne_returnsFirstPage(String page) throws Exception {
        // given
        Member me = saveMember("홍길동", "page-me");
        savePost(me, "내 첫 글");

        // when & then
        mockMvc.perform(get(MY_POST_LIST_URL).with(user(me)).param("page", page))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.content[0].title").value("내 첫 글"));
    }

    private Member saveMember(String name, String username) {
        return memberRepository.save(new Member(name, username, "password", UserRole.USER));
    }

    private void savePost(Member member, String title) {
        postRepository.save(new Post(member, title, "내용"));
    }
}
