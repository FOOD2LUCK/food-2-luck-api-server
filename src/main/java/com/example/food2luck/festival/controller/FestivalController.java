package com.example.food2luck.festival.controller;

import com.example.food2luck.festival.dto.FestivalListResponse;
import com.example.food2luck.festival.service.FestivalService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/festivals")
public class FestivalController {

    private final FestivalService festivalService;

    public FestivalController(FestivalService festivalService) {
        this.festivalService = festivalService;
    }

    @GetMapping
    public FestivalListResponse getFestivals(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lng
    ) {
        return festivalService.getFestivals(page, size, lat, lng);
    }
}
