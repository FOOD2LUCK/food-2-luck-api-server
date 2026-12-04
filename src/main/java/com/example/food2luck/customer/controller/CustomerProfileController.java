package com.example.food2luck.customer.controller;

import com.example.food2luck.customer.dto.CustomerProfileRequest;
import com.example.food2luck.customer.service.CustomerProfileService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;


@RestController
@RequestMapping("/customers/profile")
public class CustomerProfileController {

    private final CustomerProfileService service;

    public CustomerProfileController(CustomerProfileService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void register(
            @RequestBody CustomerProfileRequest request,
            Authentication authentication
    ) {
        Long userId = com.example.food2luck.common.web.CurrentUser.id(authentication);
        service.register(userId, request);
    }
}
