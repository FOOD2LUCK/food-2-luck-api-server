package com.example.food2luck.order.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.food2luck.order.entity.OrderOption;

public interface OrderOptionRepository extends JpaRepository<OrderOption, Long> {
    List<OrderOption> findByOrderIdIn(List<Long> orderIds);
}
