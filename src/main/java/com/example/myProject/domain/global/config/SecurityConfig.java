package com.example.myProject.domain.global.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity // 스프링 시큐리티 설정을 활성화합니다.
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 접근 권한 규칙을 단일 체인으로 통합합니다.
                .authorizeHttpRequests(auth -> auth
                        // 로그인/정적 리소스/H2 콘솔은 로그인 없이 접근 가능하도록 허용합니다.
                        .requestMatchers("/login", "/auth/signup", "/css/**" , "/js/**", "/h2-console/**").permitAll()
                        // 그 외의 모든 요청은 로그인(인증)이 필요합니다.
                        .anyRequest().authenticated()
                )
                // 폼 로그인 설정을 유지합니다.
                .formLogin(form -> form
                        .loginPage("/login") // 커스텀 로그인 페이지 URL입니다.
                        .loginProcessingUrl("/auth/login")
                        .defaultSuccessUrl("/board/list", true) // 로그인 성공 시 이동할 기본 페이지입니다.
                        .permitAll()
                )
                // H2 콘솔은 iframe을 사용하므로 frameOptions 설정을 완화합니다.
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                // H2 콘솔 요청에는 CSRF를 예외 처리합니다.
                .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"));

        return http.build();
    }
}