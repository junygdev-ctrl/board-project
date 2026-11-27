package com.example.myProject.domain.post;

import com.example.myProject.domain.member.Member;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Post {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 100, nullable = false)
    private String title;

    @Column(nullable = false,
            columnDefinition = "TEXT")
    private String content;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id") // DB에 member_id 라는 FK 컬럼이 생깁니다.
    private Member member;
    // <author 필드를 생성하지 않는 이유>
    //  author 필드를 따로 생성해버리면, member 객체의 author값을 수정할 때마다 모든 Post 객체의 author값을 바꿔줘야함.

    public Post(Member member, String title, String content) {
        this.member = member;
        this.title = title;
        this.content = content;
    }

    public void update(String title, String content) {
        this.title = title;
        this.content = content;
    }

    public String getWriterName() {
        return this.member.getName();
    }
}
