package com.example.food2luck.order.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "order_option")
public class OrderOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_option_id")
    private Long orderOptionId;

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(name = "option_group_id", nullable = false)
    private Long optionGroupId;

    @Column(name = "option_item_id", nullable = false)
    private Long optionItemId;

    protected OrderOption() {}

    public OrderOption(Long orderId, Long optionGroupId, Long optionItemId) {
        this.orderId = orderId;
        this.optionGroupId = optionGroupId;
        this.optionItemId = optionItemId;
    }

    public Long getOrderOptionId() { return orderOptionId; }
    public Long getOrderId() { return orderId; }
    public Long getOptionGroupId() { return optionGroupId; }
    public Long getOptionItemId() { return optionItemId; }
}
