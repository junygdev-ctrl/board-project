package com.example.myProject.domain.post;

import com.example.myProject.domain.post.exception.PostAccessDeniedException;
import com.example.myProject.domain.post.exception.PostNotFoundException;
import com.example.myProject.domain.member.Member;
import com.example.myProject.domain.member.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PostService {
    private final PostRepository postRepository;
    private final MemberRepository memberRepository;

    @Transactional
    public Post findById(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new PostNotFoundException("게시글이 없습니다."));
    }

    @Transactional
    public Page<Post> searchPostListByKeyword(String keyword, Pageable pageable) {
        return postRepository.searchByKeyword(keyword, pageable);
    }

    @Transactional
    public Page<Post> searchPostListByUserId(String keyword, Long memberId, Pageable pageable) {
        return postRepository.searchByKeywordAndUserId(keyword, memberId, pageable);
    }

    @Transactional
    public void createPost(Long userId, PostDto postDto) {
        Member member = memberRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("회원 정보를 찾을 수 없습니다."));

        Post post = new Post(member, postDto.getTitle(), postDto.getContent());
        postRepository.save(post);
    }

    @Transactional
    public void updatePost(Long memberId, PostDto postDto) {
        Post post = findById(postDto.getId());

        if (!post.getMember().getId().equals(memberId)) {
            throw new PostAccessDeniedException("본인 게시글만 수정할 수 있습니다.");
        }

        post.update(postDto.getTitle(), postDto.getContent());
        /* 트랜잭션 커밋 직전 "더티 체킹" 수행

         <흐름 정리>
         1. Hibernate: - Entity 객체의 변경사항 감지 (Dirty Checking)
                       - 변경된 속성을 기반으로 UPDATE SQL 생성
         2. Spring Transaction Manager: 트랜잭션 커밋 시 JDBC를 통해 DB에 전송
        */
    }

    public Page<Post> getPostList(Pageable pageable) {
        return postRepository.findAll(pageable);
    }

    @Transactional
    public void deletePost(Long memberId, Long id) {
        Post post = findById(id);

        if (!post.getMember().getId().equals(memberId)) {
            throw new PostAccessDeniedException("본인 게시글만 삭제할 수 있습니다.");
        }

        postRepository.deleteById(id);
    }
}
