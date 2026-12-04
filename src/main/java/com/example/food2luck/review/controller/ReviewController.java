package com.example.food2luck.review.controller;

import com.example.food2luck.review.dto.ReviewRequest;
import com.example.food2luck.review.dto.ReviewListResponse;
import com.example.food2luck.review.dto.ReviewSummaryResponse;
import com.example.food2luck.review.service.ReviewService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;


@RestController
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping("/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public void createReview(
            @RequestBody ReviewRequest request,
            Authentication authentication
    ) {
        Long userId = com.example.food2luck.common.web.CurrentUser.id(authentication);
        reviewService.createReview(userId, request);
    }


    @GetMapping("/{truckId}/reviews")
    public ReviewListResponse getReviews(@PathVariable Long truckId) {
        return reviewService.getTruckReviews(truckId);
    }

    @GetMapping("/{truckId}/reviews/summary")
    public ReviewSummaryResponse getReviewSummary(
            @PathVariable Long truckId
    ) {
        return reviewService.getReviewSummary(truckId);
    }
}

