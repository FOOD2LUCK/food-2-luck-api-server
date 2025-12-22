package com.example.food2luck.menu.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.food2luck.menu.entity.Menu;

// Menu 엔티티를 DB에서 꺼내오는 전용 인터페이스
public interface MenuRepository extends JpaRepository<Menu, Long> {

    // 트럭 단건 메뉴 조회
    List<Menu> findByTruckId(Long truckId);

    // nearby 용: 여러 트럭의 메뉴를 한 번에 조회
    List<Menu> findByTruckIdIn(List<Long> truckIds);
}
