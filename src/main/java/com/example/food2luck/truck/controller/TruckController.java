package com.example.food2luck.truck.controller;

import com.example.food2luck.common.web.CurrentUser;
import com.example.food2luck.truck.dto.TruckCard;
import com.example.food2luck.truck.dto.TruckPatchRequest;
import com.example.food2luck.truck.dto.TruckPublicDetailResponse;
import com.example.food2luck.truck.service.TruckService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/trucks")
public class TruckController {

    private final TruckService truckService;

    public TruckController(TruckService truckService) {
        this.truckService = truckService;
    }

    @PatchMapping
    public ResponseEntity<Void> patchTruck(@RequestBody TruckPatchRequest request, Authentication authentication) {
        truckService.updateMyTruck(CurrentUser.id(authentication), request);
        return ResponseEntity.ok().build();
    }

    /** Trucks within radius_km of the customer; open ones first. */
    @GetMapping("/nearby")
    public List<TruckCard> nearby(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(name = "radius_km", defaultValue = "5") double radiusKm,
            Authentication authentication
    ) {
        return truckService.nearby(lat, lng, radiusKm, CurrentUser.idOrNull(authentication));
    }

    /** The owner's own truck with its menus. */
    @GetMapping("/me")
    public TruckPublicDetailResponse myTruck(Authentication authentication) {
        return truckService.getTruckDetailForOwner(CurrentUser.id(authentication));
    }

    @GetMapping("/{truckId}")
    public TruckPublicDetailResponse getTruckDetail(@PathVariable Long truckId, Authentication authentication) {
        return truckService.getTruckPublicDetail(truckId, CurrentUser.idOrNull(authentication));
    }
}
