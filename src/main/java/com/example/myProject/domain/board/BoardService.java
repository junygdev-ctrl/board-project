package com.example.myProject.domain.board;

import com.example.myProject.domain.member.Member;
import com.example.myProject.domain.member.MemberRepository;
import com.example.myProject.domain.member.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BoardService {
    private final BoardRepository boardRepository;
    private final MemberRepository memberRepository;

    @Transactional
    public Board findById(Long id) {
        return boardRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("게시글이 없습니다."));
    }

    @Transactional
    public Page<Board> searchBoardListByKeyword(String keyword, Pageable pageable) {
        return boardRepository.searchByKeyword(keyword, pageable);
    }

    @Transactional
    public Page<Board> searchBoardListByUserId(String keyword, Long memberId, Pageable pageable) {
        return boardRepository.searchByKeywordAndUserId(keyword, memberId, pageable);
    }

    @Transactional
    public void createBoard(Long userId, BoardDto boardDto) {
        Member member = memberRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("회원 정보를 찾을 수 없습니다."));

        Board board = new Board(member, boardDto.getTitle(), boardDto.getContent());
        boardRepository.save(board);
    }

    @Transactional
    public void updateBoard(BoardDto boardDto) {
        Board board = findById(boardDto.getId());

        board.update(boardDto.getTitle(), boardDto.getContent());
        /* 트랜잭션 커밋 직전 "더티 체킹" 수행

         <흐름 정리>
         1. Hibernate: - Entity 객체의 변경사항 감지 (Dirty Checking)
                       - 변경된 속성을 기반으로 UPDATE SQL 생성
         2. Spring Transaction Manager: 트랜잭션 커밋 시 JDBC를 통해 DB에 전송
        */
    }

    public Page<Board> getBoardList(Pageable pageable) {
        return boardRepository.findAll(pageable);
    }

    @Transactional
    public void deleteBoard(Long id) {
        boardRepository.deleteById(id);
    }
}

