package com.example.food2luck.customer.controller;

import com.example.food2luck.customer.dto.CustomerProfileRequest;
import com.example.food2luck.customer.service.CustomerProfileService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/customers/profile")
public class CustomerProfileController {

    private final CustomerProfileService service;

    public CustomerProfileController(CustomerProfileService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@RequestBody CustomerProfileRequest request) {
        Long mockUserId = 1L;
        service.register(mockUserId, request);
    }
}
