package com.example.food2luck.customer.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "customer_profile")
public class CustomerProfile {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @Column(length = 50, nullable = false)
    private String nickname;

    @Column(length = 50)
    private String name;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Gender gender;

    @Column(name = "location_agree", nullable = false)
    private Boolean locationAgree;

    @Column(name = "notification_agree", nullable = false)
    private Boolean notificationAgree;

    @Enumerated(EnumType.STRING)
    @Column(name = "notification_radius", nullable = false)
    private NotificationRadius notificationRadius;

    protected CustomerProfile() {}

    public CustomerProfile(
            Long userId,
            String nickname,
            String name,
            LocalDate birthDate,
            Gender gender,
            Boolean locationAgree,
            Boolean notificationAgree,
            NotificationRadius notificationRadius
    ) {
        this.userId = userId;
        this.nickname = nickname;
        this.name = name;
        this.birthDate = birthDate;
        this.gender = gender;
        this.locationAgree = locationAgree;
        this.notificationAgree = notificationAgree;
        this.notificationRadius = notificationRadius;
    }

    // ===== Getter =====
    public Long getUserId() { return userId; }
    public String getNickname() { return nickname; }
    public String getName() { return name; }
    public LocalDate getBirthDate() { return birthDate; }
    public Gender getGender() { return gender; }
    public Boolean getLocationAgree() { return locationAgree; }
    public Boolean getNotificationAgree() { return notificationAgree; }
    public NotificationRadius getNotificationRadius() { return notificationRadius; }

    public enum Gender { MALE, FEMALE }

    public enum NotificationRadius {
        KM_1(1), KM_3(3), KM_5(5), KM_10(10);
        private final int km;
        NotificationRadius(int km) { this.km = km; }
        public int getKm() { return km; }
    }
}



