package com.example.myProject.domain.auth;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface RefreshRepository extends JpaRepository<RefreshEntity, Long> {

    Boolean existsByRefresh(String refresh);

    // refresh가 일치하는 행을 삭제하고, 삭제된 행 수를 반환
    // "이 토큰을 바로 지우고, 몇 개 지웠는지 알려 달라"의 의미.
    @Modifying
    @Transactional
    @Query("delete from RefreshEntity r where r.refresh = :refresh")
    int deleteByRefresh(@Param("refresh") String refresh);
}