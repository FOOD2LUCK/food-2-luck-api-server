package com.example.food2luck.menu.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.food2luck.menu.dto.MenuNearbyResponse;
import com.example.food2luck.menu.service.MenuService;

@RestController
@RequestMapping("/menus")
public class MenuController { // HTTP 요청을 받아 Service로 전달하고 결과를 그대로 반환

    private final MenuService menuService;

    public MenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    @GetMapping("/nearby")
    public MenuNearbyResponse getNearbyMenus(
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam(name = "radius_km") double radiusKm
    ) {
        return menuService.getNearbyMenus(lat, lon, radiusKm);
    }
}
