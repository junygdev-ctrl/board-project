package com.example.myProject.domain.board;

import com.example.myProject.domain.member.Member;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class BoardController {
    private final BoardService boardService;

    @GetMapping("/board/write")
    public String writeForm(@AuthenticationPrincipal Member member, Model model) {
        String author = member.getName();

        model.addAttribute("author", author);

        return "write";
    }

    @GetMapping("/board/updateForm")
    public String updateForm(@AuthenticationPrincipal Member member,
                             @RequestParam(name = "id") Long id, Model model) {
        Board board = boardService.findById(id);
        BoardUpdateResponseDto dto = BoardUpdateResponseDto.from(board);

        model.addAttribute("name", member.getName());
        model.addAttribute("dto", dto);

        return "update";
    }

    @GetMapping("/board/list")
    public String list(@RequestParam(name = "page", defaultValue = "1") int page,
                       @RequestParam(name = "keyword", required = false) String keyword,
                       Model model) {
        // 위 required = true로 설정하면 keyword를 입력하지 않았을 시, 400 Bad Request 에러가 발생합니다. (keyword는 검색어이므로, 필수 입력이 아닙니다.)

        // 1. 페이지 요청 정보(Pageable) 생성
        Pageable pageable = PageRequest.of(page - 1, 10, Sort.by("id").descending());

        // 2. 서비스를 통해 페이징된 데이터 가져오기 (결과 바구니는 Page 타입입니다.)
        Page<Board> boardPage = boardService.searchBoardListByKeyword(keyword, pageable);

        // 3. 모델에 담기
        model.addAttribute("boards", boardPage);
        model.addAttribute("keyword", keyword);

        return "list";
    }

//    (interface) Page<Board>: "조회된 10개의 데이터 + 전체 페이지 수 + 현재 페이지 번호" 등을 담은 결과 바구니입니다.
//    (위 Page 인터페이스는 PageImpl이라는 클래스에 의해 구현됨)
//    (interface) Pageable: "몇 번째 페이지를, 몇 개씩 가져올 것인가"에 대한 요청서입니다.

    @GetMapping("/board/myBoards") // 현재 회원의 이름을 뷰 화면에 렌더링
    public String viewMyBoardList(@AuthenticationPrincipal Member member,
                                  @RequestParam(name = "page", defaultValue = "1") int page,
                                  @RequestParam(name = "keyword", required = false) String keyword,
                                  Model model) {
        Pageable pageable = PageRequest.of(page - 1, 10, Sort.by("id").descending());

        Page<Board> boardPage = boardService.searchBoardListByUserId(keyword, member.getId(), pageable);

        model.addAttribute("name", member.getName());
        model.addAttribute("boards", boardPage);
        model.addAttribute("keyword", keyword);

        return "myBoardList";
    }

    @PostMapping("/board/save")
    public String save(@AuthenticationPrincipal Member member,
                       @Valid BoardDto boardDto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "redirect:/board/write";
        }
        Long userId = member.getId();

        boardService.createBoard(userId, boardDto);

        return "redirect:/board/list";
        // 브라우저가 자동으로 "/board/list"로 GET 요청
    }

    @PostMapping("/board/update")
    public String update(@Valid BoardDto boardDto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "update";
        }

        boardService.updateBoard(boardDto);

        return "redirect:/board/list";
    }

    @PostMapping("/board/delete")
    public String delete(Long id) {
        boardService.deleteBoard(id);

        return "redirect:/board/myBoards";
    }
}

/*
    [Page<Board> 객체] 📦
       │
       ├─► 1. 내용물 (Content) 📜
       │      └─► [ Board1, Board2, Board3, ... Board10 ] (실제 화면에 그려질 10개의 데이터)
       │
       └─► 2. 페이징 메타데이터 (Metadata) 📊
              ├─► totalElements : 145 (DB에 있는 전체 게시글 수)
              ├─► totalPages    : 15  (전체 페이지 수 = 145 / 10 한 뒤 올림)
              ├─► number        : 0   (현재 페이지 번호 - ⚠️ 내부적으론 0부터 시작!)
              ├─► size          : 10  (한 페이지당 보여줄 데이터 개수)
              ├─► hasNext       : true (다음 페이지가 존재하는지 여부)
              └─► hasPrevious   : false (이전 페이지가 존재하는지 여부)
 */