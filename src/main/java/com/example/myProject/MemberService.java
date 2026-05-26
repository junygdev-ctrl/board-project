package com.example.myProject;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberService {
    private final MemberRepository memberRepository;

    @Transactional
    public void createMember(Member input) {
        memberRepository.save(input);
    }

    @Transactional
    public Member findById(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("회원 정보가 없습니다."));
    }

    @Transactional(readOnly = true)
    public Member login(String userId, String password) {
        return memberRepository.findByUserIdAndPassword(userId, password)
                .orElse(null);
    }
}
