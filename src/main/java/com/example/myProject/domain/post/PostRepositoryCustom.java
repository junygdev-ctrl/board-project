package com.example.myProject.domain.post;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PostRepositoryCustom {
    Page<Post> searchByKeyword(String keyword, Pageable pageable);

    Page<Post> searchByUserId(Long memberId, Pageable pageable);

    Page<Post> searchByKeywordAndUserId(String keyword, Long memberId, Pageable pageable);
}
