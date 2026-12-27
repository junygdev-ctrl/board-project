package com.example.myProject.domain.member.dto;

import com.example.myProject.domain.member.Member;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Setter
@Getter
@NoArgsConstructor(force = true)
@AllArgsConstructor
public class MemberCreateDto {
    @NotBlank(message = "이름을 입력해주세요.")
    @Size(max = 30, message = "이름을 다시 확인해주세요.")
    private String name;

    @NotBlank(message = "아이디를 설정해주세요.")
    @Size(min = 5, max = 20, message = "아이디는 5~20자여야 합니다.")
    private String username;

    // 8~20자, 공백 불가, 영문자/숫자/특수문자 중 2종류 이상
    @Pattern(
            regexp = "^(?!^[A-Za-z]+$)(?!^\\d+$)(?![^A-Za-z\\d]+$)\\S{8,20}$",
            message = "비밀번호는 8~20자이며 영문자, 숫자, 특수문자 중 2종류 이상을 포함해야 합니다."
    )
    @NotBlank(message = "비밀번호를 설정해주세요.")
    private String password;


    // "내 정보" 화면에 렌더링
    public MemberCreateDto from(Member member) {
        return new MemberCreateDto(
                member.getName(),
                member.getUsername(),
                member.getPassword()
        );
    }

}


