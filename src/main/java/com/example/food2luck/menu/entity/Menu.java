package com.example.food2luck.menu.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "menu")
public class Menu { // menu 테이블을 자바로 옮겨놓은 “DB 모델”

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "menu_id")
    public Long menuId;

    @Column(name = "truck_id", nullable = false)
    public Long truckId;

    @Column(name = "menu_name", nullable = false)
    public String menuName;

    @Column(nullable = false)
    public int price;

    @Column(columnDefinition = "TEXT")
    public String description;

    @Column(name = "menu_image", length = 500)
    public String menuImage;

    @Column(name = "is_available", nullable = false)
    public boolean isAvailable;

    @Column(name = "created_at", updatable = false)
    public LocalDateTime createdAt;

    @Column(name = "updated_at")
    public LocalDateTime updatedAt;

    // JPA 필수 기본 생성자
    protected Menu() {}

    public Menu(Long truckId,
                String menuName,
                int price,
                String description,
                String menuImage,
                boolean isAvailable,
                LocalDateTime createdAt) {

        this.truckId = truckId;
        this.menuName = menuName;
        this.price = price;
        this.description = description;
        this.menuImage = menuImage;
        this.isAvailable = isAvailable;
        this.createdAt = createdAt;
        this.updatedAt = createdAt;
    }
}
