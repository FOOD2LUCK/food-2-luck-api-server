package com.example.food2luck.customer.service;

import com.example.food2luck.customer.dto.CustomerProfileRequest;
import com.example.food2luck.customer.entity.CustomerProfile;
import com.example.food2luck.customer.entity.CustomerProfile.NotificationRadius;
import com.example.food2luck.customer.repository.CustomerProfileRepository;
import org.springframework.stereotype.Service;

@Service
public class CustomerProfileService {

    private final CustomerProfileRepository repo;

    public CustomerProfileService(CustomerProfileRepository repo) {
        this.repo = repo;
    }

    public void register(Long userId, CustomerProfileRequest req) {
        if (req.nickname == null || req.nickname.isBlank()) {
            throw new IllegalArgumentException("닉네임을 입력해 주세요.");
        }
        repo.save(new CustomerProfile(
                userId,
                req.nickname.trim(),
                req.name,
                req.birthDate,
                req.gender,
                req.locationAgree == null ? Boolean.TRUE : req.locationAgree,
                req.notificationAgree == null ? Boolean.TRUE : req.notificationAgree,
                req.notificationRadius == null ? NotificationRadius.KM_3 : req.notificationRadius
        ));
    }
}
