package com.example.myProject.domain.post;

import com.example.myProject.domain.member.Member;
import com.example.myProject.domain.member.MemberRepository;
import com.example.myProject.domain.member.UserRole;
import com.example.myProject.domain.post.dto.PostUpdateDto;
import com.example.myProject.domain.post.exception.PostAccessDeniedException;
import com.example.myProject.domain.post.exception.PostNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// 커밋 707f58b 검증: 작성자가 아닌 회원이 수정/삭제하면 PostAccessDeniedException이 발생하는지
// 삭제 대상 게시글이 없는 경우(존재 여부 검사)도 함께 검증
// 스프링 컨텍스트·DB 없이 Mockito만 사용
@ExtendWith(MockitoExtension.class)
class PostServiceAuthorizationTest {

    private static final Long AUTHOR_ID = 1L;
    private static final Long OTHER_ID = 2L;
    private static final Long POST_ID = 10L;

    @Mock
    private PostRepository postRepository;

    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private PostService postService;

    private Post postWrittenBy(Long authorId) {
        Member author = Member.builder()
                .id(authorId)
                .name("작성자")
                .username("author")
                .password("password")
                .role(UserRole.USER)
                .build();
        return new Post(author, "원래 제목", "원래 내용");
    }

    @Test
    @DisplayName("타인이 수정하면 PostAccessDeniedException이 발생하고 내용은 바뀌지 않는다")
    void updatePost_byOtherMember_throwsAndKeepsContent() {
        Post post = postWrittenBy(AUTHOR_ID);
        when(postRepository.findById(POST_ID)).thenReturn(Optional.of(post));

        PostUpdateDto dto = new PostUpdateDto("바꾼 제목", "바꾼 내용");

        assertThatThrownBy(() -> postService.updatePost(OTHER_ID, dto, POST_ID))
                .isInstanceOf(PostAccessDeniedException.class)
                .hasMessage("본인 게시글만 수정할 수 있습니다.");

        assertThat(post.getTitle()).isEqualTo("원래 제목");
        assertThat(post.getContent()).isEqualTo("원래 내용");
    }

    @Test
    @DisplayName("타인이 삭제하면 PostAccessDeniedException이 발생하고 삭제는 호출되지 않는다")
    void deletePost_byOtherMember_throwsAndNeverDeletes() {
        when(postRepository.findById(POST_ID)).thenReturn(Optional.of(postWrittenBy(AUTHOR_ID)));

        assertThatThrownBy(() -> postService.deletePost(OTHER_ID, POST_ID))
                .isInstanceOf(PostAccessDeniedException.class)
                .hasMessage("본인 게시글만 삭제할 수 있습니다.");

        verify(postRepository, never()).deleteById(POST_ID);
    }

    @Test
    @DisplayName("없는 게시글을 삭제하면 PostNotFoundException이 발생하고 삭제는 호출되지 않는다")
    void deletePost_postNotFound_throwsAndNeverDeletes() {
        when(postRepository.findById(POST_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> postService.deletePost(AUTHOR_ID, POST_ID))
                .isInstanceOf(PostNotFoundException.class)
                .hasMessage("게시글이 없습니다.");

        verify(postRepository, never()).deleteById(POST_ID);
    }

    // 정상 경로 대조군: 작성자 본인이면 예외 없이 동작해야 함
    @Test
    @DisplayName("작성자 본인이 수정하면 내용이 바뀐다")
    void updatePost_byAuthor_updatesContent() {
        Post post = postWrittenBy(AUTHOR_ID);
        when(postRepository.findById(POST_ID)).thenReturn(Optional.of(post));

        postService.updatePost(AUTHOR_ID, new PostUpdateDto("바꾼 제목", "바꾼 내용"), POST_ID);

        assertThat(post.getTitle()).isEqualTo("바꾼 제목");
        assertThat(post.getContent()).isEqualTo("바꾼 내용");
    }

    @Test
    @DisplayName("작성자 본인이 삭제하면 deleteById가 호출된다")
    void deletePost_byAuthor_deletes() {
        when(postRepository.findById(POST_ID)).thenReturn(Optional.of(postWrittenBy(AUTHOR_ID)));

        postService.deletePost(AUTHOR_ID, POST_ID);

        verify(postRepository).deleteById(POST_ID);
    }
}
