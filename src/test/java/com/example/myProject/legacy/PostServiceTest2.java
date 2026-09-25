package com.example.myProject.legacy;

import com.example.myProject.domain.member.Member;
import com.example.myProject.domain.member.MemberRepository;
import com.example.myProject.domain.member.UserRole;
import com.example.myProject.domain.post.Post;
import com.example.myProject.domain.post.PostDto;
import com.example.myProject.domain.post.PostRepository;
import com.example.myProject.domain.post.PostService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

@SpringBootTest
@Transactional
public class PostServiceTest2 {
    @Autowired
    private PostService postService;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private MemberRepository memberRepository; // createPost가 회원 ID를 요구하므로 테스트용 회원 저장에 사용합니다.

    private Member createMember() {
        // createPost 시그니처 변경으로 인해 테스트에서 사용할 회원을 먼저 저장합니다.
        return memberRepository.save(new Member("작성자", "author", "password", UserRole.USER));
    }

    @Test
    @DisplayName("Save Test")
    void createPostTest() {
        Member member = createMember();
        PostDto dto = new PostDto("title", "content");

        postService.createPost(member.getId(), dto);

        List<Post> posts = postRepository.findAll();

        assertEquals(1, posts.size());
        assertEquals("title", posts.get(0).getTitle());
    }

    @Test
    @DisplayName("게시글 생성 시 정상적으로 저장되는지 확인")
    void createPostSuccessfully() {
        Member member = createMember();
        PostDto dto = new PostDto("title", "content");

        postService.createPost(member.getId(), dto);

        List<Post> posts = postRepository.findAll();
        assertEquals(1, posts.size());
        assertEquals("title", posts.get(0).getTitle());
        // 작성자 정보는 Post.member로 연결되므로, 회원 이름으로 검증합니다.
        assertEquals("작성자", posts.get(0).getMember().getName());
        assertEquals("content", posts.get(0).getContent());
    }

    @Test
    @DisplayName("빈 제목으로 게시글 생성 시 저장되는지 확인")
    void createPostWithEmptyTitle() {
        Member member = createMember();
        PostDto dto = new PostDto("", "content");

        postService.createPost(member.getId(), dto);

        List<Post> posts = postRepository.findAll();
        assertEquals(1, posts.size());
        assertEquals("", posts.get(0).getTitle());
    }

    @Test
    @DisplayName("특수문자가 포함된 게시글 생성 시 정상적으로 저장되는지 확인")
    void createPostWithSpecialCharacters() {
        Member member = createMember();
        PostDto dto = new PostDto("@#$%^&*()", "내용***");

        postService.createPost(member.getId(), dto);

        List<Post> posts = postRepository.findAll();
        assertEquals(1, posts.size());
        assertEquals("@#$%^&*()", posts.get(0).getTitle());
    }

    @Test
    @DisplayName("매우 긴 제목으로 게시글 생성 시 저장되는지 확인")
    void createPostWithLongTitle() {
        Member member = createMember();
        String longTitle = "a".repeat(1000);
        PostDto dto = new PostDto(longTitle, "content");

        postService.createPost(member.getId(), dto);

        List<Post> posts = postRepository.findAll();
        assertEquals(1, posts.size());
        assertEquals(longTitle, posts.get(0).getTitle());
    }

    @Test
    @DisplayName("다중 게시글 생성 시 각각 저장되는지 확인")
    void createMultiplePosts() {
        Member member = createMember();
        PostDto dto1 = new PostDto("title1", "content1");
        PostDto dto2 = new PostDto("title2", "content2");
        PostDto dto3 = new PostDto("title3", "content3");

        postService.createPost(member.getId(), dto1);
        postService.createPost(member.getId(), dto2);
        postService.createPost(member.getId(), dto3);

        List<Post> posts = postRepository.findAll();
        assertEquals(3, posts.size());
    }

    @Test
    @DisplayName("공백만 있는 내용으로 게시글 생성 시 저장되는지 확인")
    void createPostWithOnlyWhitespaceContent() {
        Member member = createMember();
        PostDto dto = new PostDto("title", "   ");

        postService.createPost(member.getId(), dto);

        List<Post> posts = postRepository.findAll();
        assertEquals(1, posts.size());
        assertEquals("   ", posts.get(0).getContent());
    }

    @Test
    @DisplayName("Update Test")
    void updatePostTest() {
        // Post는 작성자(Member)와의 연관관계가 필수이므로 테스트용 회원을 먼저 저장합니다.
        Member member = createMember();
        Post post = new Post(member, "title", "content");
        Post savedPost = postRepository.save(post);
        Long savedId = savedPost.getId();

        PostDto postDto = new PostDto();

        postDto.setId(savedId);
        postDto.setTitle("updated title");
        postDto.setContent("updated content");

        postService.updatePost(member.getId(), postDto);

        Post updatedPost = postService.findById(savedId);

        assertEquals("updated title", updatedPost.getTitle());
        assertEquals("updated content", updatedPost.getContent());
    }
}
