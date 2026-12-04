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

@Service
public class AnalysisService {

    /** Hourly sales look back this many days, so one quiet day does not empty the chart. */
    public static final int HOURLY_DAYS = 7;

    private final TruckRepository truckRepository;
    private final OrderRepository orderRepository;

    public AnalysisService(TruckRepository truckRepository, OrderRepository orderRepository) {
        this.truckRepository = truckRepository;
        this.orderRepository = orderRepository;
    }

    private Long truckIdOf(Long ownerId) {
        return truckRepository.findByOwnerId(ownerId)
                .orElseThrow(() -> new IllegalArgumentException("트럭이 없습니다."))
                .getTruckId();
    }

    public List<String> bestMenus(Long ownerId) {
        return orderRepository.findTopMenuNames(truckIdOf(ownerId), PageRequest.of(0, 3));
    }

    /** Items sold per hour of day over the last {@link #HOURLY_DAYS} days. */
    public List<HourlySalesDto> salesByHour(Long ownerId) {
        LocalDateTime since = LocalDate.now().minusDays(HOURLY_DAYS - 1).atStartOfDay();
        return orderRepository.countItemsByHour(truckIdOf(ownerId), since).stream()
                .map(row -> new HourlySalesDto(((Number) row[0]).intValue(), ((Number) row[1]).longValue()))
                .toList();
    }

    public TodaySummaryDto todaySummary(Long ownerId) {
        LocalDate today = LocalDate.now();
        List<Object[]> rows = orderRepository.findSalesSummary(
                truckIdOf(ownerId), today.atStartOfDay(), today.plusDays(1).atStartOfDay().minusNanos(1));
        Object[] row = rows.isEmpty() ? new Object[]{0, 0} : rows.get(0);
        return new TodaySummaryDto(((Number) row[0]).longValue(), ((Number) row[1]).longValue());
    }
}
