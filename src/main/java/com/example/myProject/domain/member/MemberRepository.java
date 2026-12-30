package com.example.myProject.domain.member;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, Long> {

    // 로그인용 기본 조회: userId/password가 일치하는 단건 회원 검색입니다. (Spring Data JPA가 자동 구현)
    java.util.Optional<Member> findByUsernameAndPassword(String userId, String password);
    java.util.Optional<Member> findByUsername(String username);
}
