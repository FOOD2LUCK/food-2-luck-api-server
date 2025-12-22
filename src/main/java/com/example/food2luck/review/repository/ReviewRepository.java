package com.example.food2luck.review.repository;

import com.example.food2luck.review.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByTruckId(Long truckId);
}

