package com.example.food2luck.review.dto;

import java.util.List;

public class ReviewSummaryResponse {

    public double averageRating;
    public int reviewCount;
    public List<ReviewItem> reviews;

    public ReviewSummaryResponse(double averageRating,
                                 int reviewCount,
                                 List<ReviewItem> reviews) {
        this.averageRating = averageRating;
        this.reviewCount = reviewCount;
        this.reviews = reviews;
    }

    public static class ReviewItem {
        public int rating;
        public String reviewText;
        public String reviewImage;

        public ReviewItem(int rating,
                          String reviewText,
                          String reviewImage) {
            this.rating = rating;
            this.reviewText = reviewText;
            this.reviewImage = reviewImage;
        }
    }
}
