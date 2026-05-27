package com.example.myProject.domain.global.config;

import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// @RequiredArgsConstructor 애노테이션을 붙여 사용
@Configuration
public class QuerydslConfig {

    @Bean // : 해당 메서드의 리턴값인 JPAQueryFactory 객체를 Spring 컨테이너에 Bean으로 저장.
    public JPAQueryFactory jpaQueryFactory(EntityManager em) {
        // EntityManagerFactory는 Spring Boot 애플리케이션이 시작될 때 JPA 설정에 따라 초기화.
        // EntityManager 자체는 트랜잭션이 시작될 때 EntityManagerFactory로부터 생성되어 트랜잭션에 바인딩.
        // "JPAQueryFactory"는 "EntityManager"를 사용해서 쿼리를 실행.

        return new JPAQueryFactory(em);
        // "이 Querydsl은 이 EntityManager를 사용해서 쿼리를 실행해라" 의미.
    }
}
