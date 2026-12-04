package com.example.food2luck.festival.service;

import com.example.food2luck.festival.dto.FestivalListResponse;
import com.example.food2luck.festival.dto.FestivalResponse;
import com.example.food2luck.festival.entity.Festival;
import com.example.food2luck.festival.repository.FestivalRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
public class FestivalService {

    private final FestivalRepository festivalRepository;

    public FestivalService(FestivalRepository festivalRepository) {
        this.festivalRepository = festivalRepository;
    }

    /** Festivals that have not ended: ongoing ones first, then the nearest, then the soonest. */
    public FestivalListResponse getFestivals(int page, int size, Double lat, Double lng) {
        LocalDate today = LocalDate.now();
        List<FestivalResponse> all = festivalRepository.findAll().stream()
                .filter(f -> !f.getEndDate().isBefore(today))
                .map(f -> FestivalResponse.from(f, lat, lng))
                .sorted(Comparator.comparing((FestivalResponse f) -> !f.ongoing)
                        .thenComparing(f -> f.distanceKm == null ? Double.MAX_VALUE : f.distanceKm)
                        .thenComparing(f -> f.startDate))
                .toList();

        int from = Math.min(Math.max(page - 1, 0) * size, all.size());
        int to = Math.min(from + size, all.size());
        return new FestivalListResponse(all.subList(from, to), page, size, all.size());
    }

    public List<Festival> upcoming() {
        LocalDate today = LocalDate.now();
        return festivalRepository.findAll().stream()
                .filter(f -> !f.getEndDate().isBefore(today))
                .sorted(Comparator.comparing(Festival::getStartDate))
                .toList();
    }
}
