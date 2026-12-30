package com.example.myProject.domain.member;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, Long> {

    java.util.Optional<Member> findByUsername(String username);
}
