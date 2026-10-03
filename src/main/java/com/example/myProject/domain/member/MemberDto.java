package com.example.myProject.domain.member;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Setter
@Getter
@NoArgsConstructor(force = true)
@AllArgsConstructor
public class MemberDto {
    @NotBlank(message = "이름을 입력해주세요.")
    @Size(max = 30, message = "이름을 다시 확인해주세요.")
    private String name;

    @NotBlank(message = "아이디를 설정해주세요.")
    private String username;

    @NotBlank(message = "비밀번호를 설정해주세요.")
    private String password;


    // "내 정보" 화면에 렌더링
    public MemberDto from(Member member) {
        return new MemberDto(
                member.getName(),
                member.getUsername(),
                member.getPassword()
        );
    }

}


