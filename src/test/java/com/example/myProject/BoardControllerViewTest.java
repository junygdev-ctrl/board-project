package com.example.myProject;

import com.example.myProject.domain.board.Board;
import com.example.myProject.domain.board.BoardRepository;
import com.example.myProject.domain.member.Member;
import com.example.myProject.domain.member.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false) // 기본 보안 필터가 리다이렉트시키는 문제를 방지하기 위해 테스트에서는 비활성화합니다.
@Transactional
@DisplayName("BoardController View 메서드 테스트")
public class BoardControllerViewTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BoardRepository boardRepository;

    @Autowired
    private MemberRepository memberRepository;

    private Long testBoardId;

    @BeforeEach
    void setUp() {
        // 테스트용 회원/게시글 데이터를 미리 저장합니다. (작성자 필드가 삭제되어 Member 연관관계를 사용합니다.)
        Member member = new Member("테스트 작성자", "tester", "password");
        Member savedMember = memberRepository.saveAndFlush(member);

        Board testBoard = new Board("테스트 제목", "테스트 내용");
        testBoard.setUser(savedMember);
        Board savedBoard = boardRepository.saveAndFlush(testBoard);
        testBoardId = savedBoard.getId();
    }

    @Test
    @DisplayName("view 메서드 - 정상 조회 시 게시글 데이터가 모델에 담기고 view 템플릿 반환")
    void viewTest_Success() throws Exception {
        // When & Then
        mockMvc.perform(get("/board/view/{id}", testBoardId))
                .andExpect(status().isOk())
                .andExpect(view().name("view"))
                .andExpect(model().attributeExists("board"))
                .andExpect(model().attribute("board", allOf(
                        hasProperty("id", equalTo(testBoardId)),
                        hasProperty("title", equalTo("테스트 제목")),
                        hasProperty("content", equalTo("테스트 내용")))));
    }

    @Test
    @DisplayName("view 메서드 - 존재하지 않는 게시글 조회 시 예외 발생")
    void viewTest_NotFound() throws Exception {
        Long nonExistentId = 99999L;

        mockMvc.perform(get("/board/view/{id}", nonExistentId))
                .andExpect(status().is5xxServerError());
    }

    @Test
    @DisplayName("view 메서드 - 모델에 BoardDto 객체(board)가 정상적으로 담김")
    void viewTest_ModelAttributes() throws Exception {
        // When & Then
        mockMvc.perform(get("/board/view/{id}", testBoardId))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("board"))
                .andExpect(model().attribute("board", notNullValue()));
    }

    @Test
    @DisplayName("view 메서드 - 게시글 정보가 정확히 변환되어 모델에 담김")
    void viewTest_DtoConversion() throws Exception {
        // When & Then
        mockMvc.perform(get("/board/view/{id}", testBoardId))
                .andExpect(status().isOk())
                .andExpect(view().name("view"))
                .andExpect(model().attribute("board", allOf(
                        hasProperty("id", equalTo(testBoardId)),
                        hasProperty("title", equalTo("테스트 제목")),
                        hasProperty("content", equalTo("테스트 내용"))
                )));
    }
}