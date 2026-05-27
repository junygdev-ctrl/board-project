package com.example.myProject.domain.global.session;

// 세션에 저장할 키들을 한 곳에 모아 오타/중복을 방지합니다.
public final class SessionConst {
    // 로그인 세션에서 회원 식별자를 저장하는 키입니다.
    public static final String LOGIN_MEMBER_ID = "LOGIN_MEMBER_ID";

    private SessionConst() {
    }
}
