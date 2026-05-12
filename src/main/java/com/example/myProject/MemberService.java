package com.example.myProject;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class MemberService {

    private final MemberRepository memberRepository;

    /**
     * 회원가입 메서드
     */
    public Long signup(String userId, String password, String name) {
        // 중복 체크
        if (memberRepository.existsByUserId(userId)) {
            throw new IllegalArgumentException("이미 존재하는 사용자 ID입니다.");
        }

        // 비밀번호 유효성 검사 (추후 암호화 처리 필요)
        if (password == null || password.length() < 4) {
            throw new IllegalArgumentException("비밀번호는 최소 4자 이상이어야 합니다.");
        }

        // Member 저장
        Member member = Member.builder()
                .userId(userId)
                .password(password) // 실제 운영 환경에서는 반드시 암호화 필요
                .name(name)
                .build();

        return memberRepository.save(member).getId();
    }

    /**
     * 로그인 메서드
     */
    @Transactional(readOnly = true)
    public Member login(String userId, String password) {
        Member member = memberRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        // 비밀번호 확인 (실제 운영 환경에서는 반드시 암호화된 비밀번호로 비교 필요)
        if (!member.getPassword().equals(password)) {
            throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
        }

        return member;
    }

    /**
     * 사용자 조회
     */
    @Transactional(readOnly = true)
    public Member findByUserId(String userId) {
        return memberRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));
    }

    /**
     * 사용자 ID 중복 체크
     */
    @Transactional(readOnly = true)
    public boolean isUserIdExists(String userId) {
        return memberRepository.existsByUserId(userId);
    }
}

