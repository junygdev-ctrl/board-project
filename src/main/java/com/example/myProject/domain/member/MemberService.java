package com.example.myProject.domain.member;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberService {
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void createMember(MemberDto input) {
        String encodedPassword = passwordEncoder.encode(input.getPassword());

        Member member = new Member(
                input.getName(),
                input.getUserId(),
                encodedPassword
        );

        memberRepository.save(member);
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
