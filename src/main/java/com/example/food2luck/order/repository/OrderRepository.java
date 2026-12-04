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
          AND o.status <> com.example.food2luck.order.entity.Order.Status.CANCEL
        GROUP BY m.menuId, m.menuName
        ORDER BY SUM(o.quantity) DESC
    """)
    List<String> findTopMenuNames(@Param("truckId") Long truckId, Pageable pageable);

    /** Rows of [hour, items sold] since the given time. */
    @Query("""
        SELECT HOUR(o.createdAt), SUM(o.quantity)
        FROM Order o
        JOIN Menu m ON o.menuId = m.menuId
        WHERE m.truckId = :truckId
          AND o.status <> com.example.food2luck.order.entity.Order.Status.CANCEL
          AND o.createdAt >= :since
        GROUP BY HOUR(o.createdAt)
        ORDER BY HOUR(o.createdAt)
    """)
    List<Object[]> countItemsByHour(@Param("truckId") Long truckId, @Param("since") LocalDateTime since);

    /** One row of [sales, distinct tickets] for orders between start and end. */
    @Query("""
        SELECT COALESCE(SUM(m.price * o.quantity), 0), COUNT(DISTINCT CONCAT(o.sessionId, '-', o.displayNumber))
        FROM Order o
        JOIN Menu m ON o.menuId = m.menuId
        WHERE m.truckId = :truckId
          AND o.status <> com.example.food2luck.order.entity.Order.Status.CANCEL
          AND o.createdAt BETWEEN :start AND :end
    """)
    List<Object[]> findSalesSummary(
            @Param("truckId") Long truckId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    @Query("SELECT COALESCE(MAX(o.displayNumber), 0) FROM Order o WHERE o.sessionId = :sessionId")
    int findMaxDisplayNumber(@Param("sessionId") Long sessionId);

    /** Waiting tickets: lines of one cart share a display number. */
    @Query("SELECT COUNT(DISTINCT o.displayNumber) FROM Order o WHERE o.sessionId = :sessionId AND o.status IN :statuses")
    long countTicketsBySessionIdAndStatusIn(@Param("sessionId") Long sessionId, @Param("statuses") List<Order.Status> statuses);

    List<Order> findBySessionIdAndDisplayNumber(Long sessionId, Integer displayNumber);

    List<Order> findBySessionIdAndStatusInOrderByCreatedAtAsc(Long sessionId, List<Order.Status> statuses);

    List<Order> findBySessionIdAndStatusInAndCreatedAtBefore(
            Long sessionId, List<Order.Status> statuses, LocalDateTime createdAt);
}
