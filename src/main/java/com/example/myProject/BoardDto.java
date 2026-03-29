package com.example.myProject;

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
public class BoardDto {
    private Long id;

    @NotBlank(message = "제목은 필수입니다.")
    @Size(max = 1000, message = "제목은 1000자 이내여야 합니다.")
    private String title;

    @NotBlank(message = "작성자는 필수입니다.")
    private String author;

    @NotBlank(message = "내용은 필수입니다.")
    private String content;

    public BoardDto(String title, String author, String content) {
        this.title = title;
        this.author = author;
        this.content = content;
    }

    public static BoardDto from(Board board) {
        return new BoardDto(
                board.getId(),
                board.getTitle(),
                board.getAuthor(),
                board.getContent()
        );
    }
}

