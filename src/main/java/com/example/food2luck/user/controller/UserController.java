package com.example.food2luck.user.controller;

import com.example.food2luck.user.dto.UserResponse;
import com.example.food2luck.user.service.UserService;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;


@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @GetMapping
    public UserResponse getMyInfo(Authentication authentication) {
        Long userId = com.example.food2luck.common.web.CurrentUser.id(authentication);
        return service.getMyInfo(userId);
    }

}
