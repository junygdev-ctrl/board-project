package com.example.myProject.domain.post.dto;

import com.example.myProject.domain.post.Post;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PostListItemDto {
    private Long id;
    private String title;
    private String writerName;

    public static PostListItemDto from(Post post) {
        return new PostListItemDto(
                post.getId(),
                post.getTitle(),
                post.getWriterName()
        );
    }
}
