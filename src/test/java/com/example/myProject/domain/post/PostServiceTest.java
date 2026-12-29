package com.example.myProject.domain.post;

import com.example.myProject.domain.member.MemberRepository;
import com.example.myProject.domain.member.exception.MemberNotFoundException;
import com.example.myProject.domain.post.dto.PostCreateDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {

    @Mock
    private PostRepository postRepository;

    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private PostService postService;

    @Test
    @DisplayName("존재하지 않는 회원이 게시글을 작성하면 MemberNotFoundException이 발생하고 저장하지 않는다")
    void createPost_memberNotFound_throwsAndNeverSaves() {
        // given
        PostCreateDto dto = new PostCreateDto("testTitle", "testContent");
        when(memberRepository.findById(1L)).thenReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> postService.createPost(1L, dto))
                .isInstanceOf(MemberNotFoundException.class)
                .hasMessage("회원 정보를 찾을 수 없습니다.");

        verify(postRepository, never()).save(any(Post.class));
    }
}
