package com.example.food2luck.review.controller;

import com.example.food2luck.review.dto.ReviewRequest;
import com.example.food2luck.review.service.ReviewService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void createReview(@RequestBody ReviewRequest request) {

        Long mockUserId = 1L; // 로그인 전 임시

        reviewService.createReview(mockUserId, request);
    }
}
