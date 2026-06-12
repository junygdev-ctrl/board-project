package com.example.myProject.domain.board;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BoardUpdateResponseDto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @NotBlank(message = "제목은 필수입니다.")
    @Size(max = 1000, message = "제목은 1000자 이내여야 합니다.")
    private String title;

    @NotBlank(message = "내용은 필수입니다.")
    private String content;

    public static BoardUpdateResponseDto from(Board board) {
        return new BoardUpdateResponseDto(
                board.getId(),
                board.getWriterName(),
                board.getTitle(),
                board.getContent()
        );
    }
}
