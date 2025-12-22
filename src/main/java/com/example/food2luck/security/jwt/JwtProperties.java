package com.example.food2luck.security.jwt;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtProperties {

    @Value("${jwt.secret}")
    public String secret;

    @Value("${jwt.access-token-expire}")
    public long accessExpire;

    @Value("${jwt.refresh-token-expire}")
    public long refreshExpire;
}
