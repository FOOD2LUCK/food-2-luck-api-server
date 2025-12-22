package com.example.food2luck.festival.service;

import com.example.food2luck.festival.dto.FestivalListResponse;
import com.example.food2luck.festival.dto.FestivalResponse;
import com.example.food2luck.festival.repository.FestivalRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class FestivalService {

    private final FestivalRepository festivalRepository;

    public FestivalService(FestivalRepository festivalRepository) {
        this.festivalRepository = festivalRepository;
    }

    public FestivalListResponse getFestivals(int page, int size) {

        PageRequest pageRequest = PageRequest.of(page - 1, size);
        Page<?> result = festivalRepository.findAll(pageRequest);

        return new FestivalListResponse(
                result.getContent().stream()
                        .map(f -> FestivalResponse.from((com.example.food2luck.festival.entity.Festival) f))
                        .collect(Collectors.toList()),
                page,
                size,
                result.getTotalElements()
        );
    }
}
