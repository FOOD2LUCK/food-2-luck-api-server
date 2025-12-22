package com.example.food2luck.order.dto;

import java.util.List;

import jakarta.persistence.criteria.CriteriaBuilder.In;

public class OrderQueueResponse {

    public List<OrderSummary> orders;

    public OrderQueueResponse(List<OrderSummary> orders) {
        this.orders = orders;
    }

    public static class OrderSummary {
        public Long order_id;
        public Integer display_number;
        public String menu_name;
        public List<OptionSummary> options;
        public String status;
        public Integer price;
        public Integer total_price;
        public Integer quantity;

        public OrderSummary(
                Long orderId,
                Integer displayNumber,
                String menuName,
                List<OptionSummary> options,
                String status,
                Integer price,
                Integer totalPrice,
                Integer quantity
        ) {
            this.order_id = orderId;
            this.display_number = displayNumber;
            this.menu_name = menuName;
            this.options = options;
            this.status = status;
            this.price = price;
            this.total_price = totalPrice;
            this.quantity = quantity;
        }
    }

    public static class OptionSummary {
        public Long option_group_id;
        public Long option_item_id;

        public OptionSummary(Long optionGroupId, Long optionItemId) {
            this.option_group_id = optionGroupId;
            this.option_item_id = optionItemId;
        }
    }
}
