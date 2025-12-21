package com.example.food2luck.user.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    public Long userId;

    @Enumerated(EnumType.STRING)
    public Role role;

    public LocalDateTime createdAt;
    public LocalDateTime lastLoginAt;
    public LocalDateTime updatedAt;

    // JPA 필수 기본 생성자
    protected User() {}

    // 필요 시 사용하는 생성자
    public User(Role role, LocalDateTime createdAt) {
        this.role = role;
        this.createdAt = createdAt;
        this.updatedAt = createdAt;
    }

    public enum Role {
        OWNER, CUSTOMER
    }
}

