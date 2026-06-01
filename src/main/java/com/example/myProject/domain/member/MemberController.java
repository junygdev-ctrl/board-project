package com.example.myProject.domain.member;

import com.example.myProject.domain.global.session.SessionConst;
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

    @GetMapping("/login")
    public String loginForm() {
        return "login";
    }

    @PostMapping("/auth/login")
    public String login(LoginRequest loginRequest, HttpServletRequest request) {
        Member loginMember = memberService.login(loginRequest.getUserId(), loginRequest.getPassword());

        HttpSession session = request.getSession(true);
        session.setAttribute(SessionConst.LOGIN_MEMBER_ID, loginMember.getId());
        return "redirect:/board/list";
    }

    @PostMapping("/auth/logout")
    public String logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        return "redirect:/login";
    }

    @PostMapping("/auth/signup")
    public String signUp(MemberDto memberDto) {
        memberService.createMember(memberDto);

        return "redirect:/login";
    }
}
