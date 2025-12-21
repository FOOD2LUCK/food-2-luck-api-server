package com.example.food2luck.favorite.entity;

import java.io.Serializable;
import java.util.Objects;

public class FavoriteId implements Serializable {

    public Long userId;
    public Long truckId;

    // JPA 필수 기본 생성자
    public FavoriteId() {}

    public FavoriteId(Long userId, Long truckId) {
        this.userId = userId;
        this.truckId = truckId;
    }

    // 복합 PK 필수
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FavoriteId)) return false;
        FavoriteId that = (FavoriteId) o;
        return Objects.equals(userId, that.userId)
                && Objects.equals(truckId, that.truckId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, truckId);
    }
}

