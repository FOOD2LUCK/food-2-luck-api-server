package com.example.food2luck.analysis.service;

import com.example.food2luck.analysis.dto.HourlySalesDto;
import com.example.food2luck.analysis.dto.TodaySummaryDto;
import com.example.food2luck.order.repository.OrderRepository;
import com.example.food2luck.truck.repository.TruckRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AnalysisService {

    private final TruckRepository truckRepository;
    private final OrderRepository orderRepository;

    public AnalysisService(
            TruckRepository truckRepository,
            OrderRepository orderRepository
    ) {
        this.truckRepository = truckRepository;
        this.orderRepository = orderRepository;
    }

    public List<String> bestMenus(Long ownerId) {

        Long truckId = truckRepository.findByOwnerId(ownerId)
                .orElseThrow(() -> new IllegalArgumentException("트럭이 없습니다."))
                .getTruckId();

        return orderRepository.findTopMenuNames(
                truckId,
                PageRequest.of(0, 3)
        );
    }

    public List<HourlySalesDto> salesByHour(Long ownerId) {

        Long truckId = truckRepository.findByOwnerId(ownerId)
                .orElseThrow(() -> new IllegalArgumentException("트럭이 없습니다."))
                .getTruckId();

        return orderRepository.countOrdersByHour(truckId)
                .stream()
                .map(row -> new HourlySalesDto(
                        ((Number) row[0]).intValue(),
                        ((Number) row[1]).longValue()
                ))
                .collect(Collectors.toList());
    }

    public TodaySummaryDto todaySummary(Long ownerId) {

        Long truckId = truckRepository.findByOwnerId(ownerId)
                .orElseThrow(() -> new IllegalArgumentException("트럭이 없습니다."))
                .getTruckId();

        LocalDate today = LocalDate.now();
        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = today.atTime(23, 59, 59);

        Object[] result = orderRepository.findTodaySummary(
                truckId, start, end
        );

        long sales = ((Number) result[0]).longValue();
        long orders = ((Number) result[1]).longValue();

        return new TodaySummaryDto(sales, orders);
    }
}
