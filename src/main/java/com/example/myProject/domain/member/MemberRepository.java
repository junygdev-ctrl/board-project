package com.example.myProject.domain.member;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, Long>, MemberRepositoryCustom {
    // 기존에는 구현 클래스(MemberRepositoryCustomImpl)를 직접 extends 해서 스프링이 커스텀 빈을 못 찾을 수 있어,
    // 커스텀 인터페이스(MemberRepositoryCustom)로 교정했습니다.

    // 로그인용 기본 조회: userId/password가 일치하는 단건 회원 검색입니다. (Spring Data JPA가 자동 구현)
    java.util.Optional<Member> findByUsernameAndPassword(String userId, String password);
    java.util.Optional<Member> findByUsername(String username);
}
