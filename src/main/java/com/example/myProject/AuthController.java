package com.example.myProject;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final MemberService memberService;

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "index";
    }

    @PostMapping("/login")
    public String login(String userId, String password) {
        // 로그인 처리 로직 - 추후 Spring Security와 통합
        try {
            memberService.login(userId, password);
            return "redirect:/board/list";
        } catch (IllegalArgumentException e) {
            return "redirect:/auth/?error=invalid";
        }
    }

    @GetMapping("/signup")
    public String signupPage() {
        return "index";
    }

    @PostMapping("/signup")
    public String signup(String userId, String password, String name) {
        try {
            memberService.signup(userId, password, name);
            return "redirect:/auth/login?success=true";
        } catch (IllegalArgumentException e) {
            return "redirect:/auth/?error=duplicate";
        }
    }
}

