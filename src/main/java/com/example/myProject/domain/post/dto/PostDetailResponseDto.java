package com.example.myProject.domain.post.dto;

import com.example.myProject.domain.post.Post;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PostDetailResponseDto {
    private Long id;
    private String name;
    private String title;
    private String content;

    // Entity -> DTO (응답용 메서드)
    public static PostDetailResponseDto from(Post post) {
        return new PostDetailResponseDto(
                post.getId(),
                post.getWriterName(),
                post.getTitle(),
                post.getContent()
        );
    }
}
