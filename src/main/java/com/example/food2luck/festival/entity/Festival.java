package com.example.food2luck.festival.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "festival")
public class Festival {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "festival_id")
    private Long festivalId;

    @Column(name = "festival_name", nullable = false)
    private String festivalName;

    @Column(nullable = false)
    private String location;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "host_org")
    private String hostOrg;

    @Column(name = "near_station")
    private String nearStation;

    @Column(name = "avg_daily_riders")
    private Integer avgDailyRiders;

    private Double latitude;

    private Double longitude;

    protected Festival() {}

    public Festival(String festivalName, String location, LocalDate startDate, LocalDate endDate,
                    String hostOrg, String nearStation, Integer avgDailyRiders,
                    Double latitude, Double longitude) {
        this.festivalName = festivalName;
        this.location = location;
        this.startDate = startDate;
        this.endDate = endDate;
        this.hostOrg = hostOrg;
        this.nearStation = nearStation;
        this.avgDailyRiders = avgDailyRiders;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }

    // ===== Getter =====
    public Long getFestivalId() { return festivalId; }
    public String getFestivalName() { return festivalName; }
    public String getLocation() { return location; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public String getHostOrg() { return hostOrg; }
    public String getNearStation() { return nearStation; }
    public Integer getAvgDailyRiders() { return avgDailyRiders; }
}
