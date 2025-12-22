package com.example.food2luck.analysis.dto;

public class TodaySummaryDto {

    public long todaySales;
    public long totalOrders;
    public long averageOrderPrice;

    public TodaySummaryDto(long todaySales, long totalOrders) {
        this.todaySales = todaySales;
        this.totalOrders = totalOrders;
        this.averageOrderPrice =
                totalOrders == 0 ? 0 : todaySales / totalOrders;
    }
}
