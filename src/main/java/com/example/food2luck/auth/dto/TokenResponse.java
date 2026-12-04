package com.example.food2luck.auth.dto;

public record TokenResponse(String accessToken, String refreshToken, Long userId, String role) {}
