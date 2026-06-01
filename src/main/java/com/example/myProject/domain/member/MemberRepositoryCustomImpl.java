package com.example.myProject.domain.member;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;

import static com.example.myProject.domain.member.QMember.member;

@RequiredArgsConstructor
public class MemberRepositoryCustomImpl implements MemberRepositoryCustom {
    private final JPAQueryFactory queryFactory;

    @Override
    public Member searchByUserInfo(Member input) {
        return queryFactory
                .selectFrom(member)
                .where(matchesAllFields(input))
                .fetchOne();
    }

    private BooleanExpression matchesAllFields(Member input) {
        return idMatches(input.getId())
                .and(nameMatches(input.getName()))
                .and(userIdMatches(input.getUsername()))
                .and(passwordMatches(input.getPassword()));
    }

    private BooleanExpression idMatches(Long id) {
        return id == null ? member.id.isNull() : member.id.eq(id);
    }

    private BooleanExpression nameMatches(String name) {
        return name == null ? member.name.isNull() : member.name.eq(name);
    }

    private BooleanExpression userIdMatches(String userId) {
        return userId == null ? member.username.isNull() : member.username.eq(userId);
    }

    private BooleanExpression passwordMatches(String password) {
        return password == null ? member.password.isNull() : member.password.eq(password);
    }
}
