package com.example.food2luck.order.repository;

import com.example.food2luck.order.entity.Order;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {


    @Query("""
        SELECT m.menuName
        FROM Order o
        JOIN Menu m ON o.menuId = m.menuId
        WHERE m.truckId = :truckId
          AND o.status <> 'CANCEL'
        GROUP BY m.menuId, m.menuName
        ORDER BY COUNT(o.orderId) DESC
    """)
    List<String> findTopMenuNames(
            @Param("truckId") Long truckId,
            Pageable pageable
    );

    @Query("""
        SELECT FUNCTION('HOUR', o.createdAt), COUNT(o.orderId)
        FROM Order o
        JOIN Menu m ON o.menuId = m.menuId
        WHERE m.truckId = :truckId
          AND o.status <> 'CANCEL'
        GROUP BY FUNCTION('HOUR', o.createdAt)
        ORDER BY FUNCTION('HOUR', o.createdAt)
    """)
    List<Object[]> countOrdersByHour(@Param("truckId") Long truckId);

    @Query("""
        SELECT COALESCE(SUM(m.price), 0), COUNT(o.orderId)
        FROM Order o
        JOIN Menu m ON o.menuId = m.menuId
        WHERE m.truckId = :truckId
          AND o.status <> 'CANCEL'
          AND o.createdAt BETWEEN :start AND :end
    """)
    Object[] findTodaySummary(
            @Param("truckId") Long truckId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    int countBySessionId(Long sessionId);
    int countBySessionIdAndStatusInAndCreatedAtBefore(
        Long sessionId,
        java.util.List<Order.Status> statuses,
        java.time.LocalDateTime createdAt
    );

    List<Order> findBySessionIdAndStatusInOrderByCreatedAtAsc(
        Long sessionId,
        List<Order.Status> statuses
    );



}
