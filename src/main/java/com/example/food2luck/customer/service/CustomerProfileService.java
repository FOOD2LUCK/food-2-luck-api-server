package com.example.food2luck.customer.service;

import com.example.food2luck.customer.dto.CustomerProfileRequest;
import com.example.food2luck.customer.entity.CustomerProfile;
import com.example.food2luck.customer.repository.CustomerProfileRepository;
import org.springframework.stereotype.Service;

@Service
public class CustomerProfileService {

    private final CustomerProfileRepository repo;

    public CustomerProfileService(CustomerProfileRepository repo) {
        this.repo = repo;
    }

    public void register(Long userId, CustomerProfileRequest req) {
        repo.save(new CustomerProfile(
                userId,
                req.nickname,
                req.name,
                req.birthDate,
                req.gender,
                req.locationAgree,
                req.notificationAgree,
                req.notificationRadius
        ));
    }
}
