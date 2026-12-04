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
        if (req.rating < 1 || req.rating > 5) {
            throw new IllegalArgumentException("별점은 1~5점으로 남겨 주세요.");
        }
        if (req.reviewText == null || req.reviewText.isBlank()) {
            throw new IllegalArgumentException("리뷰 내용을 입력해 주세요.");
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
                                    p != null ? p.getNickname() : "알 수 없음",
                                    r.rating,
                                    r.reviewText
                            );
                        })
                        .toList();

        return new ReviewListResponse(items);
    }

    public ReviewSummaryResponse getReviewSummary(Long truckId) {

        if (!truckRepository.existsById(truckId)) {
            throw new IllegalArgumentException("존재하지 않는 트럭입니다.");
        }

        List<Review> reviews = reviewRepository.findByTruckId(truckId);
        int reviewCount = reviews.size();

        double averageRating = 0.0;
        if (reviewCount > 0) {
            int sum = reviews.stream()
                    .mapToInt(r -> r.rating)
                    .sum();
            averageRating = Math.round((sum / (double) reviewCount) * 10) / 10.0;
        }

        List<ReviewSummaryResponse.ReviewItem> items =
                reviews.stream()
                        .sorted(java.util.Comparator.comparing((Review r) -> r.createdAt,
                                java.util.Comparator.nullsLast(java.util.Comparator.reverseOrder())))
                        .map(r -> new ReviewSummaryResponse.ReviewItem(
                                r.reviewId,
                                profileRepository.findById(r.userId).map(CustomerProfile::getNickname).orElse("손님"),
                                r.rating,
                                r.reviewText,
                                r.reviewImage,
                                r.createdAt
                        ))
                        .toList();

        return new ReviewSummaryResponse(
                averageRating,
                reviewCount,
                items
        );
    }
}


