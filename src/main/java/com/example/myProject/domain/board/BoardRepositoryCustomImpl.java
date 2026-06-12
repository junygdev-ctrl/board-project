package com.example.myProject.domain.board;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import static com.example.myProject.domain.board.QBoard.board;

import java.util.List;

@RequiredArgsConstructor
public class BoardRepositoryCustomImpl implements BoardRepositoryCustom {
    private final JPAQueryFactory queryFactory;

    @Override
    public Page<Board> searchByKeyword(String keyword, Pageable pageable) {
        // 1. 조건에 맞는 데이터 목록(Content)
        List<Board> content = queryFactory
                .selectFrom(board)             // 1. "Board 테이블에서 데이터를 찾을 건데,"
                .where(titleOrMemberNameContains(keyword)) // 2. "검색 조건은 이거야."
                .offset(pageable.getOffset())  // 3. "몇 번째 글부터 끊어서 가져올까?" (시작점)
                .limit(pageable.getPageSize()) // 4. "거기서부터 딱 몇 개만 가져올까?" (개수 제한)
                .fetch();                      // 5. "자, 조립 끝났으니 DB에 쿼리 날려서 리스트(List)로 가져와!"

        // 2. 조건에 맞는 전체 데이터 개수(Total)
        Long total = queryFactory
                .select(board.count())
                .from(board)
                .where(titleOrMemberNameContains(keyword))
                .fetchOne();

        // 3. 스프링이 요구하는 Page 바구니에 담아서 반환
        return new PageImpl<>(content, pageable, total != null ? total : 0L);
    }

    @Override
    public Page<Board> searchByUserId(Long memberId, Pageable pageable) {
        List<Board> myBoardList = queryFactory
                .selectFrom(board)
                .where(isMemberIdEq(memberId))
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        Long total = queryFactory
                .select(board.count())
                .from(board)
                .where(isMemberIdEq(memberId))
                .fetchOne();

        return new PageImpl<>(myBoardList, pageable, total != null ? total : 0L);
    }

    @Override
    public Page<Board> searchByKeywordAndUserId(String keyword, Long memberId, Pageable pageable) {
        List<Board> myBoardList = queryFactory
                .selectFrom(board)
                .where(isMemberIdEq(memberId), titleOrMemberNameContains(keyword))
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        Long total = queryFactory
                .select(board.count())
                .from(board)
                .where(isMemberIdEq(memberId), titleOrMemberNameContains(keyword))
                .fetchOne();

        return new PageImpl<>(myBoardList, pageable, total != null ? total : 0L);
    }

    private BooleanExpression isMemberIdEq(Long memberId) {
        if (memberId == null) {
            return null;
        }

        return board.member.id.eq(memberId); // 단순히 경로일 뿐, 실제로 접근하는 건 JVM (리플렉션 X)
        // QueryDSL이 생성한 메타 모델(Q-Class)을 통해 접근하는 표현이기 때문에 필드의 접근 제어자와는 별개.
        // fetch()가 호출되면, QueryDSL은 JPA(Hibernate 같은 구현체)에 이 조건식을 넘긴 후 SQL로 변환.
    }

    private BooleanExpression titleOrMemberNameContains(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return null;
        }

        return board.title.contains(keyword)
                .or(board.member.name.contains(keyword));
    }
}
