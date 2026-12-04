package com.example.food2luck.order.dto;

import java.util.List;

public class OrderQueueResponse {
    public Long sessionId;
    /** Waiting order lines, oldest first. */
    public List<OrderSummary> orders;
    /** The same lines grouped by ticket number. */
    public List<OrderTicketResponse> tickets;

    public OrderQueueResponse(Long sessionId, List<OrderSummary> orders, List<OrderTicketResponse> tickets) {
        this.sessionId = sessionId;
        this.orders = orders;
        this.tickets = tickets;
    }

    public static class OrderSummary {
        public Long orderId;
        public Integer displayNumber;
        public String menuName;
        public List<OptionSummary> options;
        public String status;
        public Integer price;
        public Integer totalPrice;
        public Integer quantity;

        public OrderSummary(Long orderId, Integer displayNumber, String menuName, List<OptionSummary> options,
                            String status, Integer price, Integer totalPrice, Integer quantity) {
            this.orderId = orderId;
            this.displayNumber = displayNumber;
            this.menuName = menuName;
            this.options = options;
            this.status = status;
            this.price = price;
            this.totalPrice = totalPrice;
            this.quantity = quantity;
        }
    }

    public static class OptionSummary {
        public Long optionGroupId;
        public Long optionItemId;

        public OptionSummary(Long optionGroupId, Long optionItemId) {
            this.optionGroupId = optionGroupId;
            this.optionItemId = optionItemId;
        }
    }
}
