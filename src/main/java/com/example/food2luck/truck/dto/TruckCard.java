package com.example.food2luck.truck.dto;

/** A truck as it appears in lists and on the map. */
public class TruckCard {
    public Long truckId;
    public String truckName;
    public String category;
    public String description;
    public String truckMainImage;
    public Double latitude;
    public Double longitude;
    /** Null when the customer's location is unknown or the truck has never opened. */
    public Double distanceKm;
    public boolean isActive;
    public Long sessionId;
    public double averageRating;
    public int reviewCount;
    public boolean isFavorite;
}
