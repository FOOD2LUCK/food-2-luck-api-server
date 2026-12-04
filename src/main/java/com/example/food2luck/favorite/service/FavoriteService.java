package com.example.food2luck.favorite.service;

import com.example.food2luck.favorite.dto.FavoriteListResponse;
import com.example.food2luck.favorite.dto.FavoriteRequest;
import com.example.food2luck.favorite.dto.FavoriteResponse;
import com.example.food2luck.favorite.entity.Favorite;
import com.example.food2luck.favorite.entity.FavoriteId;
import com.example.food2luck.favorite.repository.FavoriteRepository;
import com.example.food2luck.truck.dto.TruckCard;
import com.example.food2luck.truck.repository.TruckRepository;
import com.example.food2luck.truck.service.TruckCardAssembler;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final TruckRepository truckRepository;
    private final TruckCardAssembler cards;

    public FavoriteService(FavoriteRepository favoriteRepository,
                           TruckRepository truckRepository,
                           TruckCardAssembler cards) {
        this.favoriteRepository = favoriteRepository;
        this.truckRepository = truckRepository;
        this.cards = cards;
    }

    public FavoriteResponse addFavorite(Long userId, FavoriteRequest req) {
        if (req.truckId == null || !truckRepository.existsById(req.truckId)) {
            throw new IllegalArgumentException("존재하지 않는 트럭입니다.");
        }
        FavoriteId id = new FavoriteId(userId, req.truckId);
        if (!favoriteRepository.existsById(id)) {
            favoriteRepository.save(new Favorite(userId, req.truckId, LocalDateTime.now()));
        }
        return new FavoriteResponse(req.truckId, true);
    }

    public void removeFavorite(Long userId, Long truckId) {
        FavoriteId id = new FavoriteId(userId, truckId);
        if (favoriteRepository.existsById(id)) {
            favoriteRepository.deleteById(id);
        }
    }

    public FavoriteListResponse getFavorites(Long userId, int page, int size, Double lat, Double lng) {
        Page<Favorite> result = favoriteRepository.findByUserId(userId,
                PageRequest.of(Math.max(page, 1) - 1, size, Sort.by(Sort.Direction.DESC, "createdAt")));

        List<TruckCard> items = result.getContent().stream()
                .map(fav -> truckRepository.findById(fav.truckId).orElse(null))
                .filter(t -> t != null)
                .map(t -> cards.toCard(t, lat, lng, userId))
                .toList();

        return new FavoriteListResponse(page, size, result.getTotalElements(), items);
    }
}
