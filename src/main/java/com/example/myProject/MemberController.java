package com.example.myProject;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class MemberController {
    private final MemberService memberService;

    // 로그인 화면 진입: GET 분리로 폼 렌더링과 처리 책임을 명확히 했습니다.
    @GetMapping("/login")
    public String loginForm() {
        return "login";
    }

    // 기존에는 로그인 처리(POST) 없이 조회용 GET만 있어 세션 로그인이 불가능했기에,
    // 인증 성공 시 세션에 회원 식별자를 저장하는 기본 로그인 흐름을 추가했습니다.
    @PostMapping("/auth/login")
    public String login(LoginRequest loginRequest, HttpServletRequest request) {
        Member loginMember = memberService.login(loginRequest.getUserId(), loginRequest.getPassword());
        if (loginMember == null) {
            return "login";
        }

        HttpSession session = request.getSession(true);
        session.setAttribute(SessionConst.LOGIN_MEMBER_ID, loginMember.getId());
        return "redirect:/board/list";
    }



    // 기존에는 로그아웃 처리 경로가 없어 세션이 유지되는 문제가 있었기에,
    // 세션 무효화로 기본 로그아웃 흐름을 추가했습니다.
    @PostMapping("/auth/logout")
    public String logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        return "redirect:/login";
    }

    // 회원가입은 기존 흐름을 유지하되, 성공 후 로그인 화면으로 리다이렉트합니다.
    @PostMapping("/auth/signup")
    public String signUp(MemberDto memberDto) {
        Member member = new Member(memberDto.getName(),
                memberDto.getUserId(),
                memberDto.getPassword()
        );

        memberService.createMember(member);

        return "redirect:/login";
    }

//    @GetMapping("/board/myBoards")
//    public String getMyBoards(HttpSession session) {
//        Long id = (Long) session.getAttribute(SessionConst.LOGIN_MEMBER_ID);
//
//        List<Board> myBoards =
//    }
}
