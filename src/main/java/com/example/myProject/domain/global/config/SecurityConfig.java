package com.example.myProject.domain.global.config;

import com.example.myProject.domain.auth.RefreshRepository;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor // JwtProvider 주입을 위해 사용 (Lombok)
public class SecurityConfig {

    private final AuthenticationConfiguration authenticationConfiguration;
    // private final JwtProvider jwtProvider; // 토큰 생성 및 검증을 담당하는 컴포넌트 (직접 구현 필요)

    private final JWTUtil jwtUtil;

    private final Validator validator;

    private final RefreshRepository refreshRepository;


    // 비밀번호 암호화를 위한 BCryptPasswordEncoder 빈 등록
    // - 회원가입 시 비밀번호를 안전하게 암호화하여 저장
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Spring Security의 AuthenticationManager를 빈으로 등록
    // - 로그인 시 사용자의 인증(Authentication)을 담당
    @Bean
    public AuthenticationManager authenticationManager() throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, AuthenticationManager authenticationManager) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)

                .headers(headers -> headers
                        .frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin))

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/api/auth/login", "/api/auth/signup", "/api/auth/reissue").permitAll()
                        .requestMatchers("/css/**", "/js/**", "/favicon.ico", "/h2-console/**", "/error").permitAll()
                        .requestMatchers("/board/list", "/board/write", "/board/updateForm", "/board/view").permitAll()

                        .requestMatchers("/admin").hasAuthority("ADMIN")
                        .anyRequest().authenticated())

                // ExceptionTranslationFilter가 authenticationEntryPoint를 호출하면 401 반환
                // (미인증 요청에 기본값인 403 대신 401 상태 코드를 내려 달라는 의미)
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))

                // JWT 필터 추가 (UsernamePasswordAuthenticationFilter 자리를 대체하는 LoginFilter 이전에 실행)
                .addFilterBefore(new JWTFilter(jwtUtil), UsernamePasswordAuthenticationFilter.class)

                // Spring Security 내장 UsernamePasswordAuthenticationFilter 자리를
                // JSON 로그인을 처리하는 LoginFilter로 교체 (JWT 발급까지 담당)
                .addFilterAt(new LoginFilter(authenticationManager, jwtUtil, validator, refreshRepository), UsernamePasswordAuthenticationFilter.class)

                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        return http.build();
    }
}