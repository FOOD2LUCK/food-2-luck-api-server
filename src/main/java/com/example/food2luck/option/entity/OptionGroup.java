package com.example.food2luck.option.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "option_group")
public class OptionGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "option_group_id")
    private Long optionGroupId;

    @Column(name = "menu_id", nullable = false)
    private Long menuId;

    @Column(name = "title", nullable = false, length = 100)
    private String title;

    @Column(name = "is_required", nullable = false)
    private Boolean isRequired;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    protected OptionGroup() {}

    public OptionGroup(Long menuId, String title, Boolean isRequired) {
        this.menuId = menuId;
        this.title = title;
        this.isRequired = isRequired;
        this.createdAt = LocalDateTime.now();
    }

    public Long getOptionGroupId() { return optionGroupId; }
    public Long getMenuId() { return menuId; }
    public String getTitle() { return title; }
    public Boolean getIsRequired() { return isRequired; }
}
