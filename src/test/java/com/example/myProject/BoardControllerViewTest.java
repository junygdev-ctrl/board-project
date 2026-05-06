package com.example.myProject;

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
@AutoConfigureMockMvc
@Transactional
@DisplayName("BoardController View 메서드 테스트")
public class BoardControllerViewTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BoardRepository boardRepository;

    private Long testBoardId;

    @BeforeEach
    void setUp() {
        // 테스트용 게시글 데이터 미리 저장
        Board testBoard = new Board("테스트 제목", "테스트 작성자", "테스트 내용");
        Board savedBoard = boardRepository.saveAndFlush(testBoard);
        testBoardId = savedBoard.getId();
    }

    @Test
    @DisplayName("view 메서드 - 정상 조회 시 게시글 데이터가 모델에 담기고 view 템플릿 반환")
    void viewTest_Success() throws Exception {
        // When & Then
        mockMvc.perform(get("/board/view/{id}", testBoardId))
                .andExpect(status().isOk())                              // HTTP 200 OK 확인
                .andExpect(view().name("view"))                          // "view" 템플릿 반환 확인
                .andExpect(model().attributeExists("board"))             // "board" 속성이 모델에 존재
                .andExpect(model().attribute("board", allOf(
                        hasProperty("id", equalTo(testBoardId)),                 // id 일치 확인
                        hasProperty("title", equalTo("테스트 제목")),       // title 일치 확인
                        hasProperty("author", equalTo("테스트 작성자")),     // author 일치 확인
                        hasProperty("content", equalTo("테스트 내용")))));    // content 일치 확인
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
                        hasProperty("author", equalTo("테스트 작성자")),
                        hasProperty("content", equalTo("테스트 내용"))
                )));
    }
}