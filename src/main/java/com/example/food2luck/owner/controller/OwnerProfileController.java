package com.example.food2luck.owner.controller;

import com.example.food2luck.common.web.CurrentUser;
import com.example.food2luck.owner.dto.OwnerProfileRequest;
import com.example.food2luck.owner.service.OwnerProfileService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/owners/profile")
public class OwnerProfileController {

    private final OwnerProfileService service;

    public OwnerProfileController(OwnerProfileService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Long> register(@RequestBody OwnerProfileRequest request, Authentication authentication) {
        return service.register(CurrentUser.id(authentication), request);
    }
}
