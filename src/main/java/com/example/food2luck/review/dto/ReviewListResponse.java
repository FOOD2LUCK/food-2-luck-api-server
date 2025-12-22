package com.example.food2luck.review.dto;

import java.util.List;

public class ReviewListResponse {

    public List<ReviewItem> reviews;

    public ReviewListResponse(List<ReviewItem> reviews) {
        this.reviews = reviews;
    }

    public static class ReviewItem {
        public String nickname;
        public int rating;
        public String reviewText;

        public ReviewItem(String nickname, int rating, String reviewText) {
            this.nickname = nickname;
            this.rating = rating;
            this.reviewText = reviewText;
        }
    }
}
