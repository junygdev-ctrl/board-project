package com.example.myProject.domain.member;

import com.example.myProject.domain.member.dto.MemberCreateDto;
import com.example.myProject.domain.member.exception.DuplicateUsernameException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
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
    public void createMember(MemberCreateDto input) {
        memberRepository.findByUsername(input.getUsername())
                .ifPresent(m -> {
                    throw new DuplicateUsernameException("이미 사용 중인 아이디입니다.");
                });

        String encodedPassword = passwordEncoder.encode(input.getPassword());

        Member member = new Member(
                input.getName(),
                input.getUsername(),
                encodedPassword,
                UserRole.USER
        );

        try {
            memberRepository.saveAndFlush(member); // 영속성 컨텍스트(, ActionQueue)에 등록 후 flush 수행.
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateUsernameException("이미 사용 중인 아이디입니다.");
        }
    }

    @Transactional
    public Member findById(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("회원 정보가 없습니다."));
    }

    @Transactional(readOnly = true)
    public Member login(String userId, String password) {
        Member member = memberRepository.findByUsername(userId)
                .orElseThrow(() -> new IllegalArgumentException("회원 정보가 없습니다."));

        if (!passwordEncoder.matches(password, member.getPassword())) {
            throw new IllegalArgumentException("일치하는 회원 정보가 없습니다.");
        }

        return member;
    }
}
