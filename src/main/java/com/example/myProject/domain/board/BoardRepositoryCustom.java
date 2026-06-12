package com.example.myProject.domain.board;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface BoardRepositoryCustom {
    Page<Board> searchByKeyword(String keyword, Pageable pageable);

    Page<Board> searchByUserId(Long memberId, Pageable pageable);

    Page<Board> searchByKeywordAndUserId(String keyword, Long memberId, Pageable pageable);
}
