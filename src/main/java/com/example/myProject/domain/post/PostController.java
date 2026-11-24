package com.example.myProject.domain.post;

import com.example.myProject.domain.member.Member;
import com.example.myProject.domain.post.dto.PostDetailResponseDto;
import com.example.myProject.domain.post.dto.PostCreateDto;
import com.example.myProject.domain.post.dto.PostListItemDto;
import com.example.myProject.domain.post.dto.PostUpdateDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class PostController {
    private final PostService postService;

    @GetMapping("/api/posts")
    public Page<PostListItemDto> list(@RequestParam(name = "page", defaultValue = "1") int page,
                                      @RequestParam(name = "keyword", required = false) String keyword) {
        Pageable pageable = PageRequest.of(page - 1, 10, Sort.by("id").descending());

        Page<Post> postPage = postService.searchPostListByKeyword(keyword, pageable);

        return postPage.map(PostListItemDto::from);
    }

    @GetMapping("/api/posts/my")
    public Page<PostListItemDto> myPosts(@AuthenticationPrincipal Member member,
                                          @RequestParam(name = "page", defaultValue = "1") int page,
                                          @RequestParam(name = "keyword", required = false) String keyword) {
        Pageable pageable = PageRequest.of(page - 1, 10, Sort.by("id").descending());

        Page<Post> postPage = postService.searchPostListByUserId(keyword, member.getId(), pageable);

        return postPage.map(PostListItemDto::from);
    }

    @GetMapping("/api/posts/{id}")
    public PostDetailResponseDto findById(@PathVariable("id") Long id) {
        Post post = postService.findById(id);

        return PostDetailResponseDto.from(post);
    }

    @PostMapping("/api/posts")
    public ResponseEntity<?> save(@AuthenticationPrincipal Member member,
                                   @Valid @RequestBody PostCreateDto postCreateDto) {
        postService.createPost(member.getId(), postCreateDto);

        return ResponseEntity.status(HttpStatus.CREATED).body("게시글 작성 성공");
    }

    @PutMapping("/api/posts/{id}")
    public ResponseEntity<?> update(@AuthenticationPrincipal Member member,
                                     @PathVariable("id") Long id,
                                     @Valid @RequestBody PostUpdateDto postUpdateDto) {

        postService.updatePost(member.getId(), postUpdateDto, id);

        return ResponseEntity.ok("게시글 수정 성공");
    }

    @DeleteMapping("/api/posts/{id}")
    public ResponseEntity<?> delete(@AuthenticationPrincipal Member member,
                                     @PathVariable("id") Long id) {
        postService.deletePost(member.getId(), id);

        return ResponseEntity.ok("게시글 삭제 성공");
    }
}
