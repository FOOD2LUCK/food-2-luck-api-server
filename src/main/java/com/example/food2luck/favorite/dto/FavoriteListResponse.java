package com.example.food2luck.favorite.dto;

import com.example.food2luck.truck.dto.TruckCard;

import java.util.List;

public class FavoriteListResponse {
    public int page;
    public int size;
    public long total;
    public List<TruckCard> favorites;

    public FavoriteListResponse(int page, int size, long total, List<TruckCard> favorites) {
        this.page = page;
        this.size = size;
        this.total = total;
        this.favorites = favorites;
    }
}
