package com.example.myProject.domain.global.config;

public final class JwtConstants {
    public static final long ACCESS_EXPIRED_MS
            = 60 * 60 * 1000L; // 1시간

    public static final long REFRESH_EXPIRED_MS
            = 7 * 24 * 60 * 60 * 1000L; // 7일
}
