package com.example.myProject.domain.post;

import com.example.myProject.domain.member.Member;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@EntityListeners(AuditingEntityListener.class) // 엔티티의 저장·수정을 감지할 리스너 지정. JpaAuditingConfig의 @EnableJpaAuditing과 연결
// AuditingEntityListener: INSERT·UPDATE 직전에 @CreatedDate, @LastModifiedDate 필드를 채우는 Spring Data 제공 클래스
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

    @CreatedDate // 처음 저장할 때의 시각을 넣을 필드 표시. AuditingEntityListener가 읽음
    @Setter(AccessLevel.NONE) // 이 필드만 setter 생성 대상에서 제외. 시각은 Auditing만 채우도록 제한
    @Column(nullable = false, updatable = false) // updatable = false: UPDATE 문에서 이 컬럼을 제외
    private LocalDateTime createdAt; // LocalDateTime: 날짜+시간 타입(시간대 정보 없음). DB의 DATETIME(6) 컬럼과 연결

    @LastModifiedDate // 저장·수정할 때마다 그 시각으로 갱신할 필드 표시. AuditingEntityListener가 읽음
    @Setter(AccessLevel.NONE)
    @Column(nullable = false)
    private LocalDateTime updatedAt;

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
