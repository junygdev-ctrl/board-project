package com.example.myProject;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import static com.example.myProject.QBoard.board;
// QBoard는 QueryDSL이 자동으로 생성한 메타데이터 클래스이며, board는 그 안에 정의된 정적 필드.
// board: QBoard 안에 정의된 정적 필드로, Database 테이블 구조를 Java 객체로 표현한 메타데이터 모델.
// Gradle 빌드 시 Board 엔티티로부터 자동으로 생성되므로, 코드에서 직접 정의할 필요 없이 임포트해서 바로 사용할 수 있음.

import java.util.List;

@RequiredArgsConstructor
public class BoardRepositoryCustomImpl implements BoardRepositoryCustom {
    private final JPAQueryFactory queryFactory;

    @Override
    public Page<Board> searchByKeyword(String keyword, Pageable pageable) {
        // 1. 조건에 맞는 데이터 목록(Content)
        // QueryDSL이 아래 로직을 JPQL로 변환 후 Hibernate에게 전달.
        // Hibernate가 전달받은 JPQL을 SQL로 변환하여 JDBC를 통해 DB에 요청
        List<Board> content = queryFactory
                .selectFrom(board)             // 1. "Board 테이블에서 데이터를 찾을 건데,"
                .where(titleOrAuthorContains(keyword)) // 2. "검색 조건은 이거야."
                .offset(pageable.getOffset())  // 3. "몇 번째 글부터 끊어서 가져올까?" (시작점)
                .limit(pageable.getPageSize()) // 4. "거기서부터 딱 몇 개만 가져올까?" (개수 제한)
                .fetch();                      // 5. "자, 조립 끝났으니 DB에 쿼리 날려서 리스트(List)로 가져와!"

        // 2. 조건에 맞는 전체 데이터 개수(Total) 가져오기
        Long total = queryFactory
                .select(board.count())
                .from(board)
                .where(titleOrAuthorContains(keyword))
                .fetchOne();

        // 3. 스프링이 요구하는 Page 바구니에 담아서 반환
        return new PageImpl<>(content, pageable, total != null ? total : 0L);
        // content: 조회된 데이터, pageable: 페이지 정보 (페이지 번호, 사이즈), total: 전체 데이터 개수
    }

    // 💡 동적 쿼리의 핵심 로직: 역할을 분리하여 가독성을 높입니다.
    private BooleanExpression titleOrAuthorContains(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return null; // 키워드가 비어있으면 null 반환!
        }

        // 제목에 포함되거나(contains) 작성자에 포함되거나
        return board.title.contains(keyword).or(board.author.contains(keyword));
    }
}

