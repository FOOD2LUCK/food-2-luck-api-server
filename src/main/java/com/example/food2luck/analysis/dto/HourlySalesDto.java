package com.example.food2luck.analysis.dto;

public class HourlySalesDto {

    public int hour;
    public long orderCount;

    public HourlySalesDto(int hour, long orderCount) {
        this.hour = hour;
        this.orderCount = orderCount;
    }
}
