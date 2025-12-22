package com.example.food2luck.inventory.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "inventory")
public class Inventory {

    @Id
    @Column(name = "menu_id")
    public Long menuId;  // PK이자 FK

    @Column(name = "stock_quantity", nullable = false)
    public int stockQuantity;

    @Column(name = "is_available", nullable = false)
    public boolean isAvailable;

    @Column(name = "updated_at")
    public LocalDateTime updatedAt;

    protected Inventory() {}

    public Inventory(Long menuId, int stockQuantity, boolean isAvailable, LocalDateTime updatedAt) {
        this.menuId = menuId;
        this.stockQuantity = stockQuantity;
        this.isAvailable = isAvailable;
        this.updatedAt = updatedAt;
    }
}
