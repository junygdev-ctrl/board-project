package com.example.myProject;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface BoardRepositoryCustom {
    Page<Board> searchByKeyword(String keyword, Pageable pageable);
}
