package com.example.food2luck.user.repository;

import com.example.food2luck.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}