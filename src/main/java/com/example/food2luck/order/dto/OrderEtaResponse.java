package com.example.food2luck.order.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class OrderEtaResponse {

    @JsonProperty("order_id")
    public Long orderId;

    // "몇 분 남았다" 의미
    @JsonProperty("estimated_at")
    public Integer estimatedAt;

    public OrderEtaResponse(Long orderId, Integer estimatedAt) {
        this.orderId = orderId;
        this.estimatedAt = estimatedAt;
    }
}
