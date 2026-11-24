package com.example.myProject.domain.member;

import com.example.myProject.domain.member.dto.MemberCreateDto;
import com.example.myProject.domain.member.exception.DuplicateUsernameException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

// MemberService만 격리해서 검증하는 단위 테스트. DB 없이 MemberRepository를 Mock으로 대체한다.
@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private MemberService memberService;

    @Test
    @DisplayName("이미 존재하는 username으로 회원가입을 시도하면 DuplicateUsernameException이 발생한다")
    void createMember_withDuplicateUsername_throwsDuplicateUsernameException() {
        // given: DB에 username "hong123"인 회원이 이미 존재하는 상황
        Member existingMember = new Member("기존회원", "hong123", "encodedPassword", UserRole.USER);
        when(memberRepository.findByUsername("hong123")).thenReturn(Optional.of(existingMember));

        // name, password는 다르지만 username만 동일한 신규 가입 요청
        MemberCreateDto duplicateRequest = new MemberCreateDto("새로운유저", "hong123", "newPassword1234!");

        // when & then
        assertThatThrownBy(() -> memberService.createMember(duplicateRequest))
                .isInstanceOf(DuplicateUsernameException.class);
    }
}
