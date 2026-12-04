package com.example.food2luck.menu.controller;

import com.example.food2luck.common.web.CurrentUser;
import com.example.food2luck.menu.dto.MenuCreateRequest;
import com.example.food2luck.menu.dto.MenuCreateResponse;
import com.example.food2luck.menu.dto.MenuNearbyResponse;
import com.example.food2luck.menu.dto.MenuUpdateRequest;
import com.example.food2luck.menu.service.MenuService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/menus")
public class MenuController {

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

    /** /menus?truck_id=... or /menus?session_id=... (QR) */
    @GetMapping
    public Object getMenus(
            @RequestParam(required = false, name = "truck_id") Long truckId,
            @RequestParam(required = false, name = "session_id") Long sessionId
    ) {
        if (sessionId != null) {
            return menuService.getMenusBySession(sessionId);
        }
        if (truckId != null) {
            return menuService.getMenusByTruck(truckId);
        }
        throw new IllegalArgumentException("truck_id 또는 session_id 중 하나는 필요합니다.");
    }

    /** truck_id may be left out; the owner's truck is used. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MenuCreateResponse createMenu(@RequestBody MenuCreateRequest req, Authentication authentication) {
        return menuService.createMenu(CurrentUser.id(authentication), req);
    }

    @PatchMapping("/{menuId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateMenu(@PathVariable Long menuId, @RequestBody MenuUpdateRequest req,
                           Authentication authentication) {
        menuService.updateMenu(CurrentUser.id(authentication), menuId, req);
    }

    @DeleteMapping("/{menuId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMenu(@PathVariable Long menuId, Authentication authentication) {
        menuService.deleteMenu(CurrentUser.id(authentication), menuId);
    }
}
