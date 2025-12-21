package com.example.food2luck.truck.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "com/example/food2luck/truck")
public class Truck { // DB 테이블과 1:1 매핑 객체

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "truck_id")
    private Integer truck_id;

    @Column(name = "owner_id", nullable = false)
    private Integer owner_id;

    @Column(name = "truck_name", nullable = false, length = 255)
    private String truck_name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "truck_main_image", length = 500)
    private String truck_main_image;

    @Column(name = "category", columnDefinition = "TEXT")
    private String category;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime created_at;

    public Integer getTruck_id() {
        return truck_id;
    }

    public void setTruck_id(Integer truck_id) {
        this.truck_id = truck_id;
    }

    public Integer getOwner_id() {
        return owner_id;
    }

    public void setOwner_id(Integer owner_id) {
        this.owner_id = owner_id;
    }

    public String getTruck_name() {
        return truck_name;
    }

    public void setTruck_name(String truck_name) {
        this.truck_name = truck_name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTruck_main_image() {
        return truck_main_image;
    }

    public void setTruck_main_image(String truck_main_image) {
        this.truck_main_image = truck_main_image;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public LocalDateTime getCreated_at() {
        return created_at;
    }

    public void setCreated_at(LocalDateTime created_at) {
        this.created_at = created_at;
    }

}


