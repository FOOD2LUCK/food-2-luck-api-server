package com.example.food2luck.order.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.example.food2luck.order.entity.Order;

public class OrderTicketResponse {

    @JsonProperty("order_id")
    public Long orderId;

    @JsonProperty("display_number")
    public Integer displayNumber;

    public Order.Status status;

    @JsonProperty("queue_position")
    public Integer queuePosition;

    public OrderTicketResponse(
            Long orderId,
            Integer displayNumber,
            Order.Status status,
            Integer queuePosition
    ) {
        this.orderId = orderId;
        this.displayNumber = displayNumber;
        this.status = status;
        this.queuePosition = queuePosition;
    }
}
