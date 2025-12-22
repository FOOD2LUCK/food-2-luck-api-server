package com.example.food2luck.favorite.dto;

import java.util.List;

public class FavoriteListResponse {

    public int page;
    public int size;
    public long total;
    public List<FavoriteTruckItem> favorites;

    public FavoriteListResponse(int page, int size, long total,
                                List<FavoriteTruckItem> favorites) {
        this.page = page;
        this.size = size;
        this.total = total;
        this.favorites = favorites;
    }

    public static class FavoriteTruckItem {
        public Long truckId;
        public String truckName;
        public double averageRating;
        public boolean isFavorite;
        public double distanceKm;
        public boolean isOpen;

        public FavoriteTruckItem(Long truckId,
                                 String truckName,
                                 double averageRating,
                                 boolean isFavorite,
                                 double distanceKm,
                                 boolean isOpen) {
            this.truckId = truckId;
            this.truckName = truckName;
            this.averageRating = averageRating;
            this.isFavorite = isFavorite;
            this.distanceKm = distanceKm;
            this.isOpen = isOpen;
        }
    }
}
