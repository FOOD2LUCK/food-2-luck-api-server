package com.example.food2luck.owner.controller;

import com.example.food2luck.truck.dto.TruckPublicDetailResponse;
import com.example.food2luck.truck.service.TruckService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/owners")
public class OwnerController {

    private final TruckService truckService;

    public OwnerController(TruckService truckService) {
        this.truckService = truckService;
    }

    @GetMapping("/{userId}/truck")
    public TruckPublicDetailResponse getOwnerTruck(@PathVariable("userId") Long userId) {
        return truckService.getTruckDetailForOwner(userId);
    }
}
