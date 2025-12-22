package com.example.food2luck.review.service;

import com.example.food2luck.review.dto.ReviewRequest;
import com.example.food2luck.review.dto.ReviewListResponse;
import com.example.food2luck.review.dto.ReviewSummaryResponse;
import com.example.food2luck.review.entity.Review;
import com.example.food2luck.review.repository.ReviewRepository;
import com.example.food2luck.truck.repository.TruckRepository;
import com.example.food2luck.customer.repository.CustomerProfileRepository;
import com.example.food2luck.customer.entity.CustomerProfile;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final TruckRepository truckRepository;
    private final CustomerProfileRepository profileRepository;

    public ReviewService(ReviewRepository reviewRepository,
                         TruckRepository truckRepository,
                         CustomerProfileRepository profileRepository) {
        this.reviewRepository = reviewRepository;
        this.truckRepository = truckRepository;
        this.profileRepository = profileRepository;
    }

    // POST /reviews
    public void createReview(Long userId, ReviewRequest req) {

        if (!truckRepository.existsById(req.truckId)) {
            throw new IllegalArgumentException("존재하지 않는 트럭입니다.");
        }

        Review review = new Review(
                req.truckId,
                userId,
                req.rating,
                req.reviewText,
                req.reviewImage,
                LocalDateTime.now()
        );

        reviewRepository.save(review);
    }

    // GET /{truckId}/reviews
    public ReviewListResponse getTruckReviews(Long truckId) {

        List<Review> reviews = reviewRepository.findByTruckId(truckId);

        List<ReviewListResponse.ReviewItem> items =
                reviews.stream()
                        .map(r -> {
                            CustomerProfile p =
                                    profileRepository.findById(r.userId).orElse(null);

                            return new ReviewListResponse.ReviewItem(
                                    p != null ? p.nickname : "알 수 없음",
                                    r.rating,
                                    r.reviewText
                            );
                        })
                        .toList();

        return new ReviewListResponse(items);
    }

    public ReviewSummaryResponse getReviewSummary(Long truckId) {

        // 1️⃣ 트럭 존재 확인
        if (!truckRepository.existsById(truckId)) {
            throw new IllegalArgumentException("존재하지 않는 트럭입니다.");
        }

        // 2️⃣ 리뷰 조회
        List<Review> reviews = reviewRepository.findByTruckId(truckId);
        int reviewCount = reviews.size();

        // 3️⃣ 평균 평점
        double averageRating = 0.0;
        if (reviewCount > 0) {
            int sum = reviews.stream()
                    .mapToInt(r -> r.rating)
                    .sum();
            averageRating = Math.round((sum / (double) reviewCount) * 10) / 10.0;
        }

        // 4️⃣ 리뷰 리스트 변환
        List<ReviewSummaryResponse.ReviewItem> items =
                reviews.stream()
                        .map(r -> new ReviewSummaryResponse.ReviewItem(
                                r.rating,
                                r.reviewText,
                                r.reviewImage
                        ))
                        .toList();

        return new ReviewSummaryResponse(
                averageRating,
                reviewCount,
                items
        );
    }
}


