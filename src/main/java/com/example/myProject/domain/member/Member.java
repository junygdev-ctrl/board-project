package com.example.myProject.domain.member;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@AllArgsConstructor
@NoArgsConstructor(force = true)
public class Member {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 1000, nullable = false)
    private String name;
    private String userId;
    private String password;

    public Member(String name, String userId, String password) {
        this.name = name;
        this.userId = userId;
        this.password = password;
    }

    public Member(String userId, String password) {
        this.userId = userId;
        this.password = password;
    }
}
