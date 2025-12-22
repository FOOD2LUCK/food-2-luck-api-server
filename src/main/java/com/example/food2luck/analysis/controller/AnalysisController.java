package com.example.food2luck.analysis.controller;

import com.example.food2luck.analysis.dto.HourlySalesDto;
import com.example.food2luck.analysis.dto.TodaySummaryDto;
import com.example.food2luck.analysis.service.AnalysisService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/analysis")
public class AnalysisController {

    private final AnalysisService service;

    public AnalysisController(AnalysisService service) {
        this.service = service;
    }

    @GetMapping("/best-menus")
    public Map<String, List<String>> bestMenus() {
        Long mockOwnerId = 1L;
        return Map.of(
                "best_menus",
                service.bestMenus(mockOwnerId)
        );
    }

    @GetMapping("/sales-by-hour")
    public Map<String, List<HourlySalesDto>> salesByHour() {
        Long mockOwnerId = 1L;
        return Map.of(
                "sales_by_hour",
                service.salesByHour(mockOwnerId)
        );
    }

    @GetMapping("/today-summary")
    public TodaySummaryDto todaySummary() {
        Long mockOwnerId = 1L;
        return service.todaySummary(mockOwnerId);
    }
}
