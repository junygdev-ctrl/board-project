package com.example.myProject.legacy;

import com.example.myProject.domain.member.Member;
import com.example.myProject.domain.member.MemberRepository;
import com.example.myProject.domain.member.UserRole;
import com.example.myProject.domain.post.Post;
import com.example.myProject.domain.post.dto.PostCreateDto;
import com.example.myProject.domain.post.dto.PostUpdateDto;
import com.example.myProject.domain.post.PostRepository;
import com.example.myProject.domain.post.PostService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

@SpringBootTest // 스프링 컨텍스트를 불러와서 빈(Bean)을 주입받을 수 있게 합니다.
@Transactional  // 테스트가 끝나면 DB 데이터를 자동으로 롤백해줍니다. (트랜젝션 종료 시점: 더티 체킹 시점)
// (영속성 컨텍스트의 생명주기를 제어하는 트리거 역할)
public class PostServiceTest {
    @Autowired
    private PostService postService; // 테스트할 대상

    @Autowired
    private PostRepository postRepository; // 결과를 확인할 때 필요

    @Autowired
    private MemberRepository memberRepository; // createPost가 회원 ID를 요구하므로 테스트용 회원 저장에 사용합니다.

    @Test
    @DisplayName("Save Test")
    void createPostTest() {
        // createPost가 userId를 요구하도록 변경되어, 테스트용 회원을 먼저 저장합니다.
        Member member = memberRepository.save(new Member("작성자", "author", "password", UserRole.USER));
        PostCreateDto dto = new PostCreateDto("title", "content");

        postService.createPost(member.getId(), dto);

        List<Post> posts = postRepository.findAll();

        assertEquals(1, posts.size());
        assertEquals("title", posts.get(0).getTitle());
    }

    @Test
    @DisplayName("Update Test")
    void updatePostTest() {
        // Post는 작성자(Member)와의 연관관계가 필수이므로 테스트용 회원을 먼저 저장합니다.
        Member member = memberRepository.save(new Member("작성자", "author2", "password", UserRole.USER));
        Post post = new Post(member, "title", "content");
        Post savedPost = postRepository.save(post);
        Long savedId = savedPost.getId();

        PostUpdateDto postDto = new PostUpdateDto();

        postDto.setTitle("updated title");
        postDto.setContent("updated content");

        postService.updatePost(member.getId(), postDto, savedId);

        Post updatedPost = postService.findById(savedId);

        assertEquals("updated title", updatedPost.getTitle());
        assertEquals("updated content", updatedPost.getContent());
    }

    @Test
    @DisplayName("Delete Test")
    void deletePostTest() {
        // Given: 게시글이 하나 저장되어 있는 상황 (Post는 작성자 연관관계가 필수입니다)
        Member member = memberRepository.save(new Member("작성자", "author3", "password", UserRole.USER));
        Post post = new Post(member, "title", "content");
        Post savedPost = postRepository.save(post);
        Long savedId = savedPost.getId();

        // When: 해당 게시글을 삭제하는 상황
        postRepository.findById(savedId)
                .orElseThrow(() -> new IllegalArgumentException("게시글이 없습니다."));

        postService.deletePost(member.getId(), savedId);

        // then: 해당 게시글이 삭제되어 더 이상 존재하지 않는 상황
        assertEquals(0, postRepository.findAll().size());
        assertEquals(false, postRepository.findById(savedId).isPresent());
    }
}

/* @Autowired: 테스트 코드에서는 생성자 주입 대신 필드에 직접 주입받는 방식을 자주 사용합니다.
 *              단순히 편리하기 때문이죠. 또한, 테스트 클래스는 스프링 컨텍스트에서 관리되므로, @Autowired를 통해 필요한 빈을 주입받을 수 있습니다.
 */
