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

@SpringBootTest // 스프링 컨텍스트를 불러와서 빈(Bean)을 주입받을 수 있게 합니다.
@Transactional  // 테스트가 끝나면 DB 데이터를 자동으로 롤백해줍니다. (트랜젝션 종료 시점: 더티 체킹 시점)
// (영속성 컨텍스트의 생명주기를 제어하는 트리거 역할)
public class BoardServiceTest {
    @Autowired
    private BoardService boardService; // 테스트할 대상

    @Autowired
    private BoardRepository boardRepository; // 결과를 확인할 때 필요

    @Autowired
    private MemberRepository memberRepository; // createBoard가 회원 ID를 요구하므로 테스트용 회원 저장에 사용합니다.

    @Test
    @DisplayName("Save Test")
    void createBoardTest() {
        // createBoard가 userId를 요구하도록 변경되어, 테스트용 회원을 먼저 저장합니다.
        Member member = memberRepository.save(new Member("작성자", "author", "password"));
        BoardDto dto = new BoardDto("title", "content");

        boardService.createBoard(member.getId(), dto);

        List<Board> boards = boardRepository.findAll();

        assertEquals(1, boards.size());
        assertEquals("title", boards.get(0).getTitle());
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

    @Test
    @DisplayName("Delete Test")
    void deleteBoardTest() {
        // Given: 게시글이 하나 저장되어 있는 상황 (Board 생성자 시그니처 변경 반영)
        Board board = new Board("title", "content");
        Board savedBoard = boardRepository.save(board);
        Long savedId = savedBoard.getId();

        // When: 해당 게시글을 삭제하는 상황
        boardRepository.findById(savedId)
                .orElseThrow(() -> new IllegalArgumentException("게시글이 없습니다."));

        boardService.deleteBoard(savedId);

        // then: 해당 게시글이 삭제되어 더 이상 존재하지 않는 상황
        assertEquals(0, boardRepository.findAll().size());
        assertEquals(false, boardRepository.findById(savedId).isPresent());
    }
}

/* @Autowired: 테스트 코드에서는 생성자 주입 대신 필드에 직접 주입받는 방식을 자주 사용합니다.
 *              단순히 편리하기 때문이죠. 또한, 테스트 클래스는 스프링 컨텍스트에서 관리되므로, @Autowired를 통해 필요한 빈을 주입받을 수 있습니다.
 */
