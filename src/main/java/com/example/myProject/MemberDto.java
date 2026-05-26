package com.example.myProject;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor(force = true)
@RequiredArgsConstructor
public class MemberDto {
    private Long id;

    @Size(max = 30, message = "이름을 다시 확인해주세요.")
    private final String name;

    @NotBlank(message = "아이디를 설정하시오.")
    private final String userId;

    @NotBlank(message = "비밀번호를 설정하시오.")
    private final String password;


    // "내 정보" 화면에 렌더링
    public MemberDto from(Member member) {
        return new MemberDto(
                member.getName(),
                member.getUserId(),
                member.getPassword()
        );
    }

}


