package com.example.food2luck.option.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "option_item")
public class OptionItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "option_item_id")
    private Long optionItemId;

    @Column(name = "option_group_id", nullable = false)
    private Long optionGroupId;

    @Column(name = "item_text", nullable = false, length = 100)
    private String itemText;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    protected OptionItem() {}

    public OptionItem(Long optionGroupId, String itemText) {
        this.optionGroupId = optionGroupId;
        this.itemText = itemText;
        this.createdAt = LocalDateTime.now();
    }

    public Long getOptionItemId() { return optionItemId; }
    public Long getOptionGroupId() { return optionGroupId; }
    public String getItemText() { return itemText; }
}
