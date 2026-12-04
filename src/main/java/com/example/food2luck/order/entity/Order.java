package com.example.food2luck.order.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders") // ⚠️ order는 예약어라 orders 추천
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_id")
    private Long orderId;

    @Column(name = "session_id", nullable = false)
    private Long sessionId;

    @Column(name = "menu_id", nullable = false)
    private Long menuId;

    @Column(name = "user_id")
    private Long userId; // 비회원이면 null

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "display_number", nullable = false)
    private Integer displayNumber;

    @Column(name = "is_guest", nullable = false)
    private Boolean isGuest;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;


    protected Order() {
        // JPA 기본 생성자
    }

    public Order(
        Long sessionId,
        Long menuId,
        Long userId,
        Status status,
        Integer displayNumber,
        Boolean isGuest,
        Integer quantity
    ) {
        this.sessionId = sessionId;
        this.menuId = menuId;
        this.userId = userId;
        this.status = status;
        this.displayNumber = displayNumber;
        this.isGuest = isGuest;
        this.quantity = quantity;
        this.createdAt = LocalDateTime.now();
    }


    // ===== Getter =====
    public Long getOrderId() { return orderId; }
    public Long getSessionId() { return sessionId; }
    public Long getMenuId() { return menuId; }
    public Long getUserId() { return userId; }
    public Status getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public Integer getDisplayNumber() { return displayNumber; }
    public Boolean getIsGuest() { return isGuest; }
    public Integer getQuantity() { return quantity; }

    /** For demo data only: places the order in the past. */
    public void backdate(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void updateStatus(Status status) {
        this.status = status;
    }

    public enum Status {
        ORDERED,
        COOKING,
        DONE,
        CANCEL
    }
}
