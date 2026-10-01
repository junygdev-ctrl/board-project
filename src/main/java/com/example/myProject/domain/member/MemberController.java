package com.example.myProject.domain.member;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class MemberController {
    private final MemberService memberService;

    @PostMapping("/api/auth/signup")
    public ResponseEntity<?> signUp(@RequestBody @Valid MemberDto memberDto) {
        memberService.createMember(memberDto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body("회원가입 성공");
    }
}

