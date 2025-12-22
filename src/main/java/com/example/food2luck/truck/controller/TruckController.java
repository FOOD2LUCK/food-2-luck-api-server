package com.example.food2luck.truck.controller;

import com.example.food2luck.truck.dto.TruckPatchRequest;
import com.example.food2luck.truck.dto.TruckPublicDetailResponse;
import com.example.food2luck.truck.service.TruckService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/trucks")
public class TruckController {

    private final TruckService truckService;

    public TruckController(TruckService truckService) {
        this.truckService = truckService;
    }

    @PatchMapping
    public ResponseEntity<Void> patchTruck(
            @RequestBody TruckPatchRequest request,
            Authentication authentication
    ) {
        Long ownerId = (Long) authentication.getPrincipal();
        truckService.updateMyTruck(ownerId, request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{truckId}")
    public TruckPublicDetailResponse getTruckDetail(@PathVariable Long truckId) {
        return truckService.getTruckPublicDetail(truckId);
    }
}
