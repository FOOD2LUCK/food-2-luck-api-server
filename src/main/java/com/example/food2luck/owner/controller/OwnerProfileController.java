package com.example.food2luck.owner.controller;

import com.example.food2luck.owner.dto.OwnerProfileRequest;
import com.example.food2luck.owner.service.OwnerProfileService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;


@RestController
@RequestMapping("/owners/profile")
public class OwnerProfileController {

    private final OwnerProfileService service;

    public OwnerProfileController(OwnerProfileService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void register(
            @RequestBody OwnerProfileRequest request,
            Authentication authentication
    ) {
        Long userId = (Long) authentication.getPrincipal();
        service.register(userId, request);
    }

}

