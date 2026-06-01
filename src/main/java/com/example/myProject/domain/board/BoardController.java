package com.example.myProject.domain.board;

import com.example.myProject.domain.global.session.SessionConst;
import com.example.myProject.domain.member.Member;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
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
    public String updateForm(Long id, Model model) {
        Board board = boardService.findById(id);
        BoardDto boardDto = BoardDto.from(board);
        model.addAttribute("boardDto", boardDto);
        return "update";
    }

    @GetMapping("/board/list")
    public String list(
            @RequestParam(name = "page", defaultValue = "1") int page,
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
//    (위 Page 인터페이스는 이를 구현 한 PageImpl이라는 클래스에 의해 구현됨)
//    (interface) Pageable: "몇 번째 페이지를, 몇 개씩 가져올 것인가"에 대한 요청서입니다.

    @GetMapping("/board/view/{id}")
    public String view(@PathVariable Long id, Model model) {
        Board board = boardService.findById(id);
        BoardDto boardDto = BoardDto.from(board);
        model.addAttribute("board", boardDto);
        return "view";
    }

    @PostMapping("/board/save")
    public String save(@Valid BoardDto boardDto, BindingResult bindingResult, HttpSession session) {
        if (bindingResult.hasErrors()) {
            return "write";
        }

        Long userId = (Long) session.getAttribute(SessionConst.LOGIN_MEMBER_ID);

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
        return "redirect:/board/list";
    }
}