package com.example.food2luck.customer.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "customer_profile")
public class CustomerProfile {

    @Id
    @Column(name = "user_id")
    public Long userId;

    @Column(length = 50, nullable = false)
    public String nickname;

    @Column(length = 50)
    public String name;

    public LocalDate birthDate;

    @Enumerated(EnumType.STRING)
    public Gender gender;

    public Boolean locationAgree;
    public Boolean notificationAgree;

    protected CustomerProfile() {}

    public enum Gender {
        Male, Female
    }
}
