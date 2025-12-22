package com.example.food2luck.user.controller;

import com.example.food2luck.user.dto.UserResponse;
import com.example.food2luck.user.service.UserService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @GetMapping
    public UserResponse getMyInfo() {
        Long mockUserId = 1L;
        return service.getMyInfo(mockUserId);
    }
}
