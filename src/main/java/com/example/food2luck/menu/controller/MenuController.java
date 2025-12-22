package com.example.food2luck.menu.controller;

import com.example.food2luck.menu.dto.MenuNearbyResponse;
import com.example.food2luck.menu.service.MenuService;
 import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.example.food2luck.menu.dto.MenuCreateRequest;
import com.example.food2luck.menu.dto.MenuCreateResponse;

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

    // 추가: /menus?truck_id=... 또는 /menus?session_id=...
    @GetMapping
    public Object getMenus(
            @RequestParam(required = false, name = "truck_id") Long truckId,
            @RequestParam(required = false, name = "session_id") Long sessionId
    ) {
        // 1) QR 진입: session_id 우선
        if (sessionId != null) {
            return menuService.getMenusBySession(sessionId); // TruckDetailResponse 반환
        }

        // 2) 일반 조회: truck_id
        if (truckId != null) {
            return menuService.getMenusByTruck(truckId);     // List<MenuItemResponse> 반환
        }

        throw new IllegalArgumentException("truck_id 또는 session_id 중 하나는 필요합니다.");
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MenuCreateResponse createMenu(@RequestBody MenuCreateRequest req) {
        return menuService.createMenu(req);
    }

}
