package com.example.food2luck.favorite.repository;

import com.example.food2luck.favorite.entity.Favorite;
import com.example.food2luck.favorite.entity.FavoriteId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FavoriteRepository
        extends JpaRepository<Favorite, FavoriteId> {

    Page<Favorite> findByUserId(Long userId, Pageable pageable);
}
