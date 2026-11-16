package com.example.myProject.domain.post;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import static com.example.myProject.domain.member.QMember.member;
import static com.example.myProject.domain.post.QPost.post;

import java.util.List;

@RequiredArgsConstructor
public class PostRepositoryCustomImpl implements PostRepositoryCustom {
    private final JPAQueryFactory queryFactory;

    @Override
    public Page<Post> searchByKeyword(String keyword, Pageable pageable) {
        // 1. 조건에 맞는 데이터 목록(Content)
        List<Post> content = queryFactory
                .selectFrom(post) // Post 엔티티를 통째로 조회.
                .leftJoin(post.member, member).fetchJoin()
                .where(titleOrMemberNameContains(keyword)) // 암묵적 JOIN -> 위에서 명시적으로 join을 수행했으므로 미수행.
                // 위에서 member.name을 참고하지만, 이는 필터링 용도로만 JOIN을 수행한 것이므로 member 프록시가 채워지지는 않음.
                // -> 위에서 fetch join을 수행했으니 post의 member 필드가 영속성 컨텍스트에 채워짐.
                .offset(pageable.getOffset())  // (시작점)
                .limit(pageable.getPageSize())
                .orderBy(post.id.desc())
                .fetch();

        // 2. 조건에 맞는 전체 데이터 개수(Total)
        Long total = queryFactory
                .select(post.count())
                .from(post)
                .where(titleOrMemberNameContains(keyword))
                .fetchOne();

        // 3. 스프링이 요구하는 Page 바구니에 담아서 반환
        return new PageImpl<>(content, pageable, total != null ? total : 0L);
    }

    @Override
    public Page<Post> searchByUserId(Long memberId, Pageable pageable) {
        List<Post> myPostList = queryFactory
                .selectFrom(post)
                .where(isMemberIdEq(memberId))
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .orderBy(post.id.desc())
                .fetch();

        Long total = queryFactory
                .select(post.count())
                .from(post)
                .where(isMemberIdEq(memberId))
                .fetchOne();

        return new PageImpl<>(myPostList, pageable, total != null ? total : 0L);
    }

    @Override
    public Page<Post> searchByKeywordAndUserId(String keyword, Long memberId, Pageable pageable) {
        List<Post> myPostList = queryFactory
                .selectFrom(post)
                .where(isMemberIdEq(memberId), titleOrMemberNameContains(keyword))
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .orderBy(post.id.desc())
                .fetch();

        Long total = queryFactory
                .select(post.count())
                .from(post)
                .where(isMemberIdEq(memberId), titleOrMemberNameContains(keyword))
                .fetchOne();

        return new PageImpl<>(myPostList, pageable, total != null ? total : 0L);
    }

    private BooleanExpression isMemberIdEq(Long memberId) {
        if (memberId == null) {
            return null;
        }

        return post.member.id.eq(memberId); // 단순히 경로일 뿐, 실제로 접근하는 건 JVM (리플렉션 X)
        // QueryDSL이 생성한 메타 모델(Q-Class)을 통해 접근하는 표현이기 때문에 필드의 접근 제어자와는 별개.
        // fetch()가 호출되면, QueryDSL은 JPA(Hibernate 같은 구현체)에 이 조건식을 넘긴 후 SQL로 변환.
    }

    private BooleanExpression titleOrMemberNameContains(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return null;
        }

        return post.title.contains(keyword)
                .or(post.member.name.contains(keyword));
    }
}
