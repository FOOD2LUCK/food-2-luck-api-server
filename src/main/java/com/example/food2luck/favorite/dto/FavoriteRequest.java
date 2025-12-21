package com.example.food2luck.favorite.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class FavoriteRequest {

    @JsonProperty("truck_id")
    public Long truckId;
}

