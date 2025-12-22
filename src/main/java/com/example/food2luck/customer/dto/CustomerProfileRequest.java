package com.example.food2luck.customer.dto;

import com.example.food2luck.customer.entity.CustomerProfile.*;
import java.time.LocalDate;

public class CustomerProfileRequest {
    public String nickname;
    public String name;
    public LocalDate birthDate;
    public Gender gender;
    public Boolean locationAgree;
    public Boolean notificationAgree;
    public NotificationRadius notificationRadius;
}
