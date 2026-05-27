package com.example.myProject;

import com.example.myProject.domain.board.Board;
import com.example.myProject.domain.board.BoardDto;
import com.example.myProject.domain.board.BoardRepository;
import com.example.myProject.domain.board.BoardService;
import com.example.myProject.domain.member.Member;
import com.example.myProject.domain.member.MemberRepository;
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

    @Autowired
    private MemberRepository memberRepository; // createBoard가 회원 ID를 요구하므로 테스트용 회원 저장에 사용합니다.

    private Member createMember() {
        // createBoard 시그니처 변경으로 인해 테스트에서 사용할 회원을 먼저 저장합니다.
        return memberRepository.save(new Member("작성자", "author", "password"));
    }

    @Test
    @DisplayName("Save Test")
    void createBoardTest() {
        Member member = createMember();
        BoardDto dto = new BoardDto("title", "content");

        boardService.createBoard(member.getId(), dto);

        List<Board> boards = boardRepository.findAll();

        assertEquals(1, boards.size());
        assertEquals("title", boards.get(0).getTitle());
    }

    @Test
    @DisplayName("게시글 생성 시 정상적으로 저장되는지 확인")
    void createBoardSuccessfully() {
        Member member = createMember();
        BoardDto dto = new BoardDto("title", "content");

        boardService.createBoard(member.getId(), dto);

        List<Board> boards = boardRepository.findAll();
        assertEquals(1, boards.size());
        assertEquals("title", boards.get(0).getTitle());
        // 작성자 정보는 Board.user로 연결되므로, 회원 이름으로 검증합니다.
        assertEquals("작성자", boards.get(0).getUser().getName());
        assertEquals("content", boards.get(0).getContent());
    }

    @Test
    @DisplayName("빈 제목으로 게시글 생성 시 저장되는지 확인")
    void createBoardWithEmptyTitle() {
        Member member = createMember();
        BoardDto dto = new BoardDto("", "content");

        boardService.createBoard(member.getId(), dto);

        List<Board> boards = boardRepository.findAll();
        assertEquals(1, boards.size());
        assertEquals("", boards.get(0).getTitle());
    }

    @Test
    @DisplayName("특수문자가 포함된 게시글 생성 시 정상적으로 저장되는지 확인")
    void createBoardWithSpecialCharacters() {
        Member member = createMember();
        BoardDto dto = new BoardDto("@#$%^&*()", "내용***");

        boardService.createBoard(member.getId(), dto);

        List<Board> boards = boardRepository.findAll();
        assertEquals(1, boards.size());
        assertEquals("@#$%^&*()", boards.get(0).getTitle());
    }

    @Test
    @DisplayName("매우 긴 제목으로 게시글 생성 시 저장되는지 확인")
    void createBoardWithLongTitle() {
        Member member = createMember();
        String longTitle = "a".repeat(1000);
        BoardDto dto = new BoardDto(longTitle, "content");

        boardService.createBoard(member.getId(), dto);

        List<Board> boards = boardRepository.findAll();
        assertEquals(1, boards.size());
        assertEquals(longTitle, boards.get(0).getTitle());
    }

    @Test
    @DisplayName("다중 게시글 생성 시 각각 저장되는지 확인")
    void createMultipleBoards() {
        Member member = createMember();
        BoardDto dto1 = new BoardDto("title1", "content1");
        BoardDto dto2 = new BoardDto("title2", "content2");
        BoardDto dto3 = new BoardDto("title3", "content3");

        boardService.createBoard(member.getId(), dto1);
        boardService.createBoard(member.getId(), dto2);
        boardService.createBoard(member.getId(), dto3);

        List<Board> boards = boardRepository.findAll();
        assertEquals(3, boards.size());
    }

    @Test
    @DisplayName("공백만 있는 내용으로 게시글 생성 시 저장되는지 확인")
    void createBoardWithOnlyWhitespaceContent() {
        Member member = createMember();
        BoardDto dto = new BoardDto("title", "   ");

        boardService.createBoard(member.getId(), dto);

        List<Board> boards = boardRepository.findAll();
        assertEquals(1, boards.size());
        assertEquals("   ", boards.get(0).getContent());
    }

    @Test
    @DisplayName("Update Test")
    void updateBoardTest() {
        // Board 생성자가 (title, content)로 변경되어 기존 author 인자를 제거했습니다.
        Board board = new Board("title", "content");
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