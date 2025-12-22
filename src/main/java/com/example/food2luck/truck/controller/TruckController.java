package com.example.food2luck.truck.controller;

import com.example.food2luck.truck.dto.TruckPatchRequest;
import com.example.food2luck.truck.service.TruckService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/trucks")
public class TruckController {

    private final TruckService truckService;

    public TruckController(TruckService truckService) {
        this.truckService = truckService;
    }

    @PatchMapping
    public ResponseEntity<Void> patchTruck(@RequestBody TruckPatchRequest request) {
        Long ownerId = 1L; // 로그인 전 임시
        truckService.updateMyTruck(ownerId, request);
        return ResponseEntity.ok().build();
    }
}
