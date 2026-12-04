package com.example.food2luck.order.dto;

import com.example.food2luck.order.entity.Order;

import java.time.LocalDateTime;
import java.util.List;

/** A ticket: every order line that shares one display number in a session. */
public class OrderTicketResponse {
    public Long orderId;
    public Long sessionId;
    public Integer displayNumber;
    public Order.Status status;
    /** Tickets still waiting ahead of this one. */
    public Integer queuePosition;
    /** Minutes until ready, roughly. */
    public Integer estimatedMinutes;
    public Long truckId;
    public String truckName;
    public LocalDateTime createdAt;
    public int totalPrice;
    public List<Line> items;

    public static class Line {
        public Long orderId;
        public Long menuId;
        public String menuName;
        public int quantity;
        public int price;
        public Order.Status status;

        public Line(Long orderId, Long menuId, String menuName, int quantity, int price, Order.Status status) {
            this.orderId = orderId;
            this.menuId = menuId;
            this.menuName = menuName;
            this.quantity = quantity;
            this.price = price;
            this.status = status;
        }
    }
}
