package com.example.food2luck.review.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "review")
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long reviewId;

    public Long menuId;
    public Long userId;
    public int rating;

    @Column(columnDefinition = "TEXT")
    public String reviewText;

    public String reviewImage;
    public LocalDateTime createdAt;

    protected Review() {}

    public Review(Long menuId, Long userId, int rating,
                  String reviewText, String reviewImage,
                  LocalDateTime createdAt) {
        this.menuId = menuId;
        this.userId = userId;
        this.rating = rating;
        this.reviewText = reviewText;
        this.reviewImage = reviewImage;
        this.createdAt = createdAt;
    }
}
