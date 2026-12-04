package com.example.food2luck.truck.service;

import com.example.food2luck.favorite.entity.FavoriteId;
import com.example.food2luck.favorite.repository.FavoriteRepository;
import com.example.food2luck.review.entity.Review;
import com.example.food2luck.review.repository.ReviewRepository;
import com.example.food2luck.session.entity.BusinessSession;
import com.example.food2luck.session.repository.BusinessSessionRepository;
import com.example.food2luck.truck.dto.TruckCard;
import com.example.food2luck.truck.entity.Truck;
import com.example.food2luck.util.DistanceUtil;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class TruckCardAssembler {

    private final ReviewRepository reviewRepository;
    private final BusinessSessionRepository sessionRepository;
    private final FavoriteRepository favoriteRepository;

    public TruckCardAssembler(ReviewRepository reviewRepository,
                              BusinessSessionRepository sessionRepository,
                              FavoriteRepository favoriteRepository) {
        this.reviewRepository = reviewRepository;
        this.sessionRepository = sessionRepository;
        this.favoriteRepository = favoriteRepository;
    }

    public TruckCard toCard(Truck truck, Double lat, Double lng, Long userIdOrNull) {
        TruckCard c = new TruckCard();
        c.truckId = truck.getTruckId();
        c.truckName = truck.getTruckName();
        c.category = truck.getCategory();
        c.description = truck.getDescription();
        c.truckMainImage = truck.getTruckMainImage();

        Optional<BusinessSession> open = sessionRepository.findFirstByTruckIdAndIsActiveTrue(truck.getTruckId());
        c.isActive = open.isPresent();
        c.sessionId = open.map(s -> s.sessionId).orElse(null);
        c.latitude = open.map(s -> s.latitude).orElse(truck.getLatitude());
        c.longitude = open.map(s -> s.longitude).orElse(truck.getLongitude());
        if (lat != null && lng != null && c.latitude != null && c.longitude != null) {
            c.distanceKm = DistanceUtil.calculate(lat, lng, c.latitude, c.longitude);
        }

        List<Review> reviews = reviewRepository.findByTruckId(truck.getTruckId());
        c.reviewCount = reviews.size();
        c.averageRating = reviews.isEmpty() ? 0.0
                : Math.round(reviews.stream().mapToInt(r -> r.rating).average().orElse(0) * 10) / 10.0;

        c.isFavorite = userIdOrNull != null
                && favoriteRepository.existsById(new FavoriteId(userIdOrNull, truck.getTruckId()));
        return c;
    }
}
