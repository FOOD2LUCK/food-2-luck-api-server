package com.example.food2luck.analysis.controller;

import com.example.food2luck.analysis.dto.HourlySalesDto;
import com.example.food2luck.analysis.dto.TodaySummaryDto;
import com.example.food2luck.analysis.service.AnalysisService;
import com.example.food2luck.common.web.CurrentUser;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
    public Map<String, List<String>> bestMenus(Authentication authentication) {
        return Map.of("best_menus", service.bestMenus(CurrentUser.id(authentication)));
    }

    @GetMapping("/sales-by-hour")
    public Map<String, Object> salesByHour(Authentication authentication) {
        List<HourlySalesDto> rows = service.salesByHour(CurrentUser.id(authentication));
        return Map.of("days", AnalysisService.HOURLY_DAYS, "sales_by_hour", rows);
    }

    @GetMapping("/today-summary")
    public TodaySummaryDto todaySummary(Authentication authentication) {
        return service.todaySummary(CurrentUser.id(authentication));
    }
}
