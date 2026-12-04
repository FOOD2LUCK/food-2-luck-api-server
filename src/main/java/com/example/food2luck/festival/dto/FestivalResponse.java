package com.example.food2luck.festival.dto;

import com.example.food2luck.festival.entity.Festival;
import com.example.food2luck.util.DistanceUtil;

import java.time.LocalDate;

public class FestivalResponse {
    public Long festivalId;
    public String festivalName;
    public String location;
    public LocalDate startDate;
    public LocalDate endDate;
    public String hostOrg;
    public String nearStation;
    /** Average daily riders at the nearest station: how many people pass by. */
    public Integer avgDailyRiders;
    public Double latitude;
    public Double longitude;
    public Double distanceKm;
    public boolean ongoing;

    public static FestivalResponse from(Festival f, Double lat, Double lng) {
        FestivalResponse res = new FestivalResponse();
        res.festivalId = f.getFestivalId();
        res.festivalName = f.getFestivalName();
        res.location = f.getLocation();
        res.startDate = f.getStartDate();
        res.endDate = f.getEndDate();
        res.hostOrg = f.getHostOrg();
        res.nearStation = f.getNearStation();
        res.avgDailyRiders = f.getAvgDailyRiders();
        res.latitude = f.getLatitude();
        res.longitude = f.getLongitude();
        if (lat != null && lng != null && f.getLatitude() != null && f.getLongitude() != null) {
            res.distanceKm = DistanceUtil.calculate(lat, lng, f.getLatitude(), f.getLongitude());
        }
        LocalDate today = LocalDate.now();
        res.ongoing = !today.isBefore(f.getStartDate()) && !today.isAfter(f.getEndDate());
        return res;
    }
}
