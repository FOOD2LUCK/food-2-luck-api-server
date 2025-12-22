package com.example.food2luck.auth.repository;

import com.example.food2luck.auth.entity.Auth;
import com.example.food2luck.auth.entity.Provider;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AuthRepository extends JpaRepository<Auth, Long> {


    Optional<Auth> findByProviderAndProviderUserId(
            Provider provider,
            String providerUserId
    );
}
