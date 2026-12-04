package com.example.food2luck.favorite.controller;

import com.example.food2luck.common.web.CurrentUser;
import com.example.food2luck.favorite.dto.FavoriteListResponse;
import com.example.food2luck.favorite.dto.FavoriteRequest;
import com.example.food2luck.favorite.dto.FavoriteResponse;
import com.example.food2luck.favorite.service.FavoriteService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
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
    public FavoriteResponse addFavorite(@RequestBody FavoriteRequest request, Authentication authentication) {
        return favoriteService.addFavorite(CurrentUser.id(authentication), request);
    }

    @DeleteMapping("/{truckId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeFavorite(@PathVariable Long truckId, Authentication authentication) {
        favoriteService.removeFavorite(CurrentUser.id(authentication), truckId);
    }

    @GetMapping
    public FavoriteListResponse getFavorites(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lng,
            Authentication authentication
    ) {
        return favoriteService.getFavorites(CurrentUser.id(authentication), page, size, lat, lng);
    }
}
