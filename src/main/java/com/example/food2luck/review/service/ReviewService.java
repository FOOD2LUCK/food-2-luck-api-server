package com.example.food2luck.review.service;

import com.example.food2luck.review.dto.ReviewRequest;
import com.example.food2luck.review.entity.Review;
import com.example.food2luck.review.repository.ReviewRepository;
import com.example.food2luck.menu.repository.MenuRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final MenuRepository menuRepository;

    public ReviewService(ReviewRepository reviewRepository,
                         MenuRepository menuRepository) {
        this.reviewRepository = reviewRepository;
        this.menuRepository = menuRepository;
    }

    public void createReview(Long userId, ReviewRequest req) {

        if (!menuRepository.existsById(req.menuId)) {
            throw new IllegalArgumentException("존재하지 않는 메뉴입니다.");
        }

        if (req.rating < 1 || req.rating > 5) {
            throw new IllegalArgumentException("평점은 1~5 사이여야 합니다.");
        }

        Review review = new Review(
                req.menuId,
                userId,
                req.rating,
                req.reviewText,
                req.reviewImage,
                LocalDateTime.now()
        );

        reviewRepository.save(review);
    }
}

