package com.example.myProject;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity // 스프링 시큐리티 설정을 활성화!
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // 로그인 페이지나 CSS, 이미지 같은 정적 리소스는 로그인 안 해도 접근 가능하게 열어줍니다.
                        .requestMatchers("/login", "/css/**", "/js/**").permitAll()
                        // 그 외의 모든 요청은 로그인(인증)을 해야만 접근할 수 있게 막습니다.
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login") // ⭐ 여기가 핵심! 내가 만든 로그인 페이지 URL 주소를 적어줍니다.
                        .defaultSuccessUrl("/board/list", true) // 로그인 성공 시 이동할 메인 페이지 주소
                        .permitAll()
                );

        return http.build();
    }
}