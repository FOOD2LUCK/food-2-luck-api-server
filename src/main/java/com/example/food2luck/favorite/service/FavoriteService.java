package com.example.food2luck.favorite.service;

import com.example.food2luck.favorite.dto.FavoriteListResponse;
import com.example.food2luck.favorite.dto.FavoriteRequest;
import com.example.food2luck.favorite.dto.FavoriteResponse;
import com.example.food2luck.favorite.entity.Favorite;
import com.example.food2luck.favorite.entity.FavoriteId;
import com.example.food2luck.favorite.repository.FavoriteRepository;
import com.example.food2luck.review.repository.ReviewRepository;
import com.example.food2luck.session.repository.BusinessSessionRepository;
import com.example.food2luck.truck.entity.Truck;
import com.example.food2luck.truck.repository.TruckRepository;
import com.example.food2luck.util.DistanceUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final TruckRepository truckRepository;
    private final ReviewRepository reviewRepository;
    private final BusinessSessionRepository sessionRepository;

    public FavoriteService(FavoriteRepository favoriteRepository,
                           TruckRepository truckRepository,
                           ReviewRepository reviewRepository,
                           BusinessSessionRepository sessionRepository) {
        this.favoriteRepository = favoriteRepository;
        this.truckRepository = truckRepository;
        this.reviewRepository = reviewRepository;
        this.sessionRepository = sessionRepository;
    }

    public FavoriteResponse addFavorite(Long userId, FavoriteRequest req) {

        if (!truckRepository.existsById(req.truckId)) {
            throw new IllegalArgumentException("존재하지 않는 트럭입니다.");
        }

        FavoriteId id = new FavoriteId(userId, req.truckId);

        if (favoriteRepository.existsById(id)) {
            return new FavoriteResponse(req.truckId, true);
        }

        Favorite favorite =
                new Favorite(userId, req.truckId, LocalDateTime.now());

        favoriteRepository.save(favorite);

        return new FavoriteResponse(req.truckId, true);
    }

    public void removeFavorite(Long userId, Long truckId) {

        if (!truckRepository.existsById(truckId)) {
            throw new IllegalArgumentException("존재하지 않는 트럭입니다.");
        }

        FavoriteId id = new FavoriteId(userId, truckId);

        if (!favoriteRepository.existsById(id)) {
            throw new IllegalArgumentException("관심 등록된 트럭이 아닙니다.");
        }

        favoriteRepository.deleteById(id);
    }
    public FavoriteListResponse getFavorites(Long userId,
                                             int page,
                                             int size,
                                             Double lat,
                                             Double lng) {

        Pageable pageable = PageRequest.of(
                page - 1, size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        Page<Favorite> pageResult =
                favoriteRepository.findByUserId(userId, pageable);

        List<FavoriteListResponse.FavoriteTruckItem> items =
                pageResult.getContent().stream().map(fav -> {

                    Truck truck =
                            truckRepository.findById(fav.truckId).orElseThrow();

                    // 평균 평점
                    var reviews =
                            reviewRepository.findByTruckId(truck.getTruckId());

                    double avgRating =
                            reviews.isEmpty() ? 0.0 :
                                    Math.round(
                                            reviews.stream()
                                                    .mapToInt(r -> r.rating)
                                                    .average()
                                                    .orElse(0.0) * 10
                                    ) / 10.0;

                    // 영업 여부 + 거리
                    var sessionOpt =
                            sessionRepository
                                    .findFirstByTruckIdAndIsActiveTrue(truck.getTruckId());

                    boolean isOpen = sessionOpt.isPresent();

                    double distance = 0.0;
                    if (lat != null && lng != null && sessionOpt.isPresent()) {
                        distance = DistanceUtil.calculate(
                                lat, lng,
                                sessionOpt.get().latitude,
                                sessionOpt.get().longitude
                        );
                    }

                    return new FavoriteListResponse.FavoriteTruckItem(
                            truck.getTruckId(),
                            truck.getTruckName(),
                            avgRating,
                            true,
                            distance,
                            isOpen
                    );
                }).toList();

        return new FavoriteListResponse(
                page,
                size,
                pageResult.getTotalElements(),
                items
        );
    }

}
