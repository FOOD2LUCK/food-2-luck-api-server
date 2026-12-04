package com.example.food2luck.gpt.service;

import com.example.food2luck.analysis.dto.HourlySalesDto;
import com.example.food2luck.analysis.dto.TodaySummaryDto;
import com.example.food2luck.festival.dto.FestivalResponse;

import java.util.List;

/** What the assistant knows about the owner's truck when it answers. */
public record OwnerContext(
        String truckName,
        String category,
        String description,
        boolean open,
        Double latitude,
        Double longitude,
        TodaySummaryDto today,
        List<String> bestMenus,
        List<HourlySalesDto> salesByHour,
        List<FestivalResponse> festivals
) {
    public String describe() {
        StringBuilder sb = new StringBuilder();
        sb.append("트럭 이름: ").append(truckName).append('\n');
        sb.append("업종: ").append(category).append('\n');
        sb.append("소개: ").append(description).append('\n');
        sb.append("지금 영업 중: ").append(open ? "예" : "아니오").append('\n');
        sb.append("오늘 매출: ").append(today.todaySales).append("원, 주문 ").append(today.totalOrders).append("건\n");
        sb.append("많이 팔린 메뉴: ").append(bestMenus.isEmpty() ? "아직 없음" : String.join(", ", bestMenus)).append('\n');
        sb.append("최근 7일 시간대별 판매 수량: ");
        salesByHour.forEach(h -> sb.append(h.hour).append("시 ").append(h.orderCount).append("개, "));
        sb.append('\n').append("다가오는 축제 (가까운 순):\n");
        festivals.stream().limit(5).forEach(f -> sb.append("- ").append(f.festivalName)
                .append(" | ").append(f.location)
                .append(" | ").append(f.startDate).append("~").append(f.endDate)
                .append(" | 근처 역 ").append(f.nearStation)
                .append(" 하루 평균 승하차 ").append(f.avgDailyRiders).append("명")
                .append(f.distanceKm == null ? "" : " | 트럭에서 " + f.distanceKm + "km")
                .append('\n'));
        return sb.toString();
    }
}
