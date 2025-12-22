package com.example.food2luck.review.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ReviewRequest {

    @JsonProperty("truck_id")
    public Long truckId;

    public int rating;

    @JsonProperty("review_text")
    public String reviewText;

    @JsonProperty("review_image")
    public String reviewImage;
}
