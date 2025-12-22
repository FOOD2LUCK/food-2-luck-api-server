package com.example.food2luck.inventory.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.food2luck.inventory.entity.Inventory;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {
}
