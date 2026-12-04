package com.example.food2luck.review.dto;

import java.time.LocalDateTime;
import java.util.List;

public class ReviewSummaryResponse {
    public double averageRating;
    public int reviewCount;
    /** Newest first. */
    public List<ReviewItem> reviews;

    public ReviewSummaryResponse(double averageRating, int reviewCount, List<ReviewItem> reviews) {
        this.averageRating = averageRating;
        this.reviewCount = reviewCount;
        this.reviews = reviews;
    }

    public static class ReviewItem {
        public Long reviewId;
        public String nickname;
        public int rating;
        public String reviewText;
        public String reviewImage;
        public LocalDateTime createdAt;

        public ReviewItem(Long reviewId, String nickname, int rating, String reviewText,
                          String reviewImage, LocalDateTime createdAt) {
            this.reviewId = reviewId;
            this.nickname = nickname;
            this.rating = rating;
            this.reviewText = reviewText;
            this.reviewImage = reviewImage;
            this.createdAt = createdAt;
        }
    }
}
