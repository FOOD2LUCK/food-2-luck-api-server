package com.example.food2luck.truck.repository;

import com.example.food2luck.truck.entity.Truck;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TruckRepository extends JpaRepository<Truck, Long> {
    Optional<Truck> findByOwnerId(Long ownerId);
    List<Truck> findAll();
}
