package com.example.myProject.domain.member;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class LoginRequest {
    // 로그인 폼 입력을 바인딩하는 DTO입니다.
    private String userId;
    private String password;

    // 기존에는 로그인 입력을 담는 전용 DTO가 없어 컨트롤러 바인딩이 모호했기에 분리했습니다.
}
