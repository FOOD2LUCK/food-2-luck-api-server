package com.example.food2luck.order.dto;

import java.util.List;

/** Several menus ordered together; they share one ticket number. */
public class CartOrderRequest {
    public Long sessionId;
    public List<Item> items;

    public static class Item {
        public Long menuId;
        public Integer quantity;
        public List<OrderCreateRequest.OptionSelection> options;
    }
}
