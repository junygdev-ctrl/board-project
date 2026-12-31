package com.example.myProject.domain.member;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ViewController {

    @GetMapping("/")
    public String home() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/board/list")
    public String boardList() {
        return "list";
    }

    @GetMapping("/board/write")
    public String writeForm() {
        return "write";
    }

    @GetMapping("/board/myPosts")
    public String myPosts() {
        return "myPostList";
    }

    @GetMapping("/board/updateForm")
    public String updateForm() {
        return "update";
    }

    @GetMapping("/board/view")
    public String view() {
        return "view";
    }
}
