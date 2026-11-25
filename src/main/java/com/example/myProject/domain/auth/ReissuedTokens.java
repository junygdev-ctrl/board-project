package com.example.myProject.domain.auth;

// 재발급된 Access·Refresh 토큰 쌍을 서비스에서 컨트롤러로 전달하는 객체
public record ReissuedTokens(String access, String refresh) {
}
