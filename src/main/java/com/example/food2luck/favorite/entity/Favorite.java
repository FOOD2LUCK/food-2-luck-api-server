package com.example.food2luck.favorite.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "favorite")
@IdClass(FavoriteId.class)
public class Favorite {

    @Id
    @Column(name = "user_id")
    public Long userId;

    @Id
    @Column(name = "truck_id")
    public Long truckId;

    public LocalDateTime createdAt;

    // JPA 필수
    protected Favorite() {}

    public Favorite(Long userId, Long truckId, LocalDateTime createdAt) {
        this.userId = userId;
        this.truckId = truckId;
        this.createdAt = createdAt;
    }
}


