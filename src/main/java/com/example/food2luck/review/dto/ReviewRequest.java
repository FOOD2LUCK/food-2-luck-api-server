package com.example.food2luck.review.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ReviewRequest {

    @JsonProperty("menu_id")
    public Long menuId;

    public int rating;

    @JsonProperty("review_text")
    public String reviewText;

    @JsonProperty("review_image")
    public String reviewImage;
}
