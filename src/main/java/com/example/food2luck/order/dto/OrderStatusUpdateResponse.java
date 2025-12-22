package com.example.food2luck.order.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.example.food2luck.order.entity.Order;

public class OrderStatusUpdateResponse {

    @JsonProperty("order_id")
    public Long orderId;

    public Order.Status status;

    public OrderStatusUpdateResponse(Long orderId, Order.Status status) {
        this.orderId = orderId;
        this.status = status;
    }
}
