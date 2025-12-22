package com.example.food2luck.session.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "business_session")
public class BusinessSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "session_id")
    public Long sessionId;

    @Column(name = "truck_id", nullable = false)
    public Long truckId;

    @Column(name = "start_time")
    public LocalDateTime startTime;

    @Column(name = "end_time")
    public LocalDateTime endTime;

    @Column(name = "latitude")
    public Double latitude;

    @Column(name = "longitude")
    public Double longitude;

    @Column(name = "is_active")
    public Boolean isActive;

    // JPA 기본 생성자
    protected BusinessSession() {}

    public BusinessSession(Long truckId,
                           LocalDateTime startTime,
                           LocalDateTime endTime,
                           Double latitude,
                           Double longitude,
                           Boolean isActive) {
        this.truckId = truckId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.latitude = latitude;
        this.longitude = longitude;
        this.isActive = isActive;
    }
}
