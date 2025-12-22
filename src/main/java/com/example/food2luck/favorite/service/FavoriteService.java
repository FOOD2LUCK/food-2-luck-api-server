package com.example.food2luck.favorite.service;

import com.example.food2luck.favorite.dto.FavoriteRequest;
import com.example.food2luck.favorite.dto.FavoriteResponse;
import com.example.food2luck.favorite.entity.Favorite;
import com.example.food2luck.favorite.entity.FavoriteId;
import com.example.food2luck.favorite.repository.FavoriteRepository;
import com.example.food2luck.truck.repository.TruckRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final TruckRepository truckRepository; // ✅ 추가

    public FavoriteService(FavoriteRepository favoriteRepository,
                           TruckRepository truckRepository) {
        this.favoriteRepository = favoriteRepository;
        this.truckRepository = truckRepository;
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


}
