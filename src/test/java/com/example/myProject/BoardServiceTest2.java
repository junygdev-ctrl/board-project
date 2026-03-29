package com.example.myProject;

import com.example.myProject.Board;
import com.example.myProject.BoardDto;
import com.example.myProject.BoardRepository;
import com.example.myProject.BoardService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

@SpringBootTest
@Transactional
public class BoardServiceTest2 {
    @Autowired
    private BoardService boardService;

    @Autowired
    private BoardRepository boardRepository;

    @Test
    @DisplayName("Save Test")
    void createBoardTest() {
        BoardDto dto = new BoardDto("title", "author", "content");

        boardService.createBoard(dto);

        List<Board> boards = boardRepository.findAll();

        assertEquals(1, boards.size());
        assertEquals("title", boards.get(0).getTitle());
    }

    @Test
    @DisplayName("게시글 생성 시 정상적으로 저장되는지 확인")
    void createBoardSuccessfully() {
        BoardDto dto = new BoardDto("title", "author", "content");

        boardService.createBoard(dto);

        List<Board> boards = boardRepository.findAll();
        assertEquals(1, boards.size());
        assertEquals("title", boards.get(0).getTitle());
        assertEquals("author", boards.get(0).getAuthor());
        assertEquals("content", boards.get(0).getContent());
    }

    @Test
    @DisplayName("빈 제목으로 게시글 생성 시 저장되는지 확인")
    void createBoardWithEmptyTitle() {
        BoardDto dto = new BoardDto("", "author", "content");

        boardService.createBoard(dto);

        List<Board> boards = boardRepository.findAll();
        assertEquals(1, boards.size());
        assertEquals("", boards.get(0).getTitle());
    }

    @Test
    @DisplayName("특수문자가 포함된 게시글 생성 시 정상적으로 저장되는지 확인")
    void createBoardWithSpecialCharacters() {
        BoardDto dto = new BoardDto("@#$%^&*()", "작성자!@#", "내용***");

        boardService.createBoard(dto);

        List<Board> boards = boardRepository.findAll();
        assertEquals(1, boards.size());
        assertEquals("@#$%^&*()", boards.get(0).getTitle());
    }

    @Test
    @DisplayName("매우 긴 제목으로 게시글 생성 시 저장되는지 확인")
    void createBoardWithLongTitle() {
        String longTitle = "a".repeat(1000);
        BoardDto dto = new BoardDto(longTitle, "author", "content");

        boardService.createBoard(dto);

        List<Board> boards = boardRepository.findAll();
        assertEquals(1, boards.size());
        assertEquals(longTitle, boards.get(0).getTitle());
    }

    @Test
    @DisplayName("다중 게시글 생성 시 각각 저장되는지 확인")
    void createMultipleBoards() {
        BoardDto dto1 = new BoardDto("title1", "author1", "content1");
        BoardDto dto2 = new BoardDto("title2", "author2", "content2");
        BoardDto dto3 = new BoardDto("title3", "author3", "content3");

        boardService.createBoard(dto1);
        boardService.createBoard(dto2);
        boardService.createBoard(dto3);

        List<Board> boards = boardRepository.findAll();
        assertEquals(3, boards.size());
    }

    @Test
    @DisplayName("공백만 있는 내용으로 게시글 생성 시 저장되는지 확인")
    void createBoardWithOnlyWhitespaceContent() {
        BoardDto dto = new BoardDto("title", "author", "   ");

        boardService.createBoard(dto);

        List<Board> boards = boardRepository.findAll();
        assertEquals(1, boards.size());
        assertEquals("   ", boards.get(0).getContent());
    }

    @Test
    @DisplayName("Update Test")
    void updateBoardTest() {
        Board board = new Board("title", "author", "content");
        Board savedBoard = boardRepository.save(board);
        Long savedId = savedBoard.getId();

        BoardDto boardDto = new BoardDto();

        boardDto.setId(savedId);
        boardDto.setTitle("updated title");
        boardDto.setContent("updated content");

        boardService.updateBoard(boardDto);

        Board updatedBoard = boardService.findById(savedId);

        assertEquals("updated title", updatedBoard.getTitle());
        assertEquals("updated content", updatedBoard.getContent());
    }
}