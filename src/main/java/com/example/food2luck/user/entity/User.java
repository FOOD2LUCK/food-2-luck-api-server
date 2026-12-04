package com.example.food2luck.user.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    @Enumerated(EnumType.STRING)
    private Role role;

    private LocalDateTime createdAt;

    private LocalDateTime lastLoginAt;

    protected User() {}

    public User(Role role) {
        this.role = role;
        this.createdAt = LocalDateTime.now();
    }

    public Long getUserId() { return userId; }
    public Role getRole() { return role; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getLastLoginAt() { return lastLoginAt; }

    public void changeRole(Role role) { this.role = role; }
    public void touchLogin() { this.lastLoginAt = LocalDateTime.now(); }

    public enum Role {
        OWNER, CUSTOMER
    }
}
