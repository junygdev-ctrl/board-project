package com.example.myProject.domain.global.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

// 메인 클래스에 붙이면 JPA를 띄우지 않는 @WebMvcTest까지 적용되어 실패하므로 별도 클래스로 분리
@Configuration
@EnableJpaAuditing // 시각 자동 기록(Auditing) 기능을 켜는 스위치. 없으면 Post의 AuditingEntityListener가 동작하지 않음
public class JpaAuditingConfig {
}
