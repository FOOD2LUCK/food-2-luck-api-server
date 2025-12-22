package com.example.food2luck.order.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.example.food2luck.order.entity.Order;

public class OrderCreateResponse {

    @JsonProperty("order_id")
    public Long orderId;

    @JsonProperty("display_number")
    public Integer displayNumber;

    public Order.Status status;

    public OrderCreateResponse(Long orderId, Integer displayNumber, Order.Status status) {
        this.orderId = orderId;
        this.displayNumber = displayNumber;
        this.status = status;
    }
}
