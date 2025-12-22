package com.example.food2luck.favorite.controller;

import com.example.food2luck.favorite.dto.FavoriteListResponse;
import com.example.food2luck.favorite.dto.FavoriteRequest;
import com.example.food2luck.favorite.dto.FavoriteResponse;
import com.example.food2luck.favorite.service.FavoriteService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FavoriteResponse addFavorite(@RequestBody FavoriteRequest request) {

        // 로그인 아직 없어서 임시 사용자
        Long mockUserId = 1L;

        return favoriteService.addFavorite(mockUserId, request);
    }

    @DeleteMapping("/{truckId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeFavorite(@PathVariable Long truckId) {
        Long mockUserId = 1L;
        favoriteService.removeFavorite(mockUserId, truckId);
    }
    @GetMapping
    public FavoriteListResponse getFavorites(
            @RequestParam int page,
            @RequestParam int size,
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lng
    ) {
        Long mockUserId = 1L;
        return favoriteService.getFavorites(
                mockUserId, page, size, lat, lng
        );
    }

}
