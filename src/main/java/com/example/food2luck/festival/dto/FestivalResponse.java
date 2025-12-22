package com.example.food2luck.festival.dto;

import com.example.food2luck.festival.entity.Festival;
import java.time.LocalDate;

public class FestivalResponse {

    public String festivalName;
    public String location;
    public LocalDate startDate;
    public LocalDate endDate;
    public String hostOrg;
    public String nearStation;
    public Integer avgDailyRiders;

    public static FestivalResponse from(Festival festival) {
        FestivalResponse res = new FestivalResponse();
        res.festivalName = festival.getFestivalName();
        res.location = festival.getLocation();
        res.startDate = festival.getStartDate();
        res.endDate = festival.getEndDate();
        res.hostOrg = festival.getHostOrg();
        res.nearStation = festival.getNearStation();
        res.avgDailyRiders = festival.getAvgDailyRiders();
        return res;
    }
}
