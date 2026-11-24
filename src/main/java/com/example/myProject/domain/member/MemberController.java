package com.example.myProject.domain.member;

import com.example.myProject.domain.member.dto.MemberCreateDto;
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
    public ResponseEntity<?> signUp(@RequestBody @Valid MemberCreateDto memberCreateDto) {
        memberService.createMember(memberCreateDto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body("회원가입 성공");
    }
}

