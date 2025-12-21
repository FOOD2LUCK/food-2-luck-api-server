package com.example.food2luck.favorite.dto;

public class FavoriteResponse {

    public Long truck_id;
    public boolean is_favorite;

    public FavoriteResponse(Long truckId, boolean isFavorite) {
        this.truck_id = truckId;
        this.is_favorite = isFavorite;
    }
}

