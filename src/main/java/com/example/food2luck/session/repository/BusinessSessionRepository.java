package com.example.food2luck.session.repository;

import com.example.food2luck.session.entity.BusinessSession;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BusinessSessionRepository
        extends JpaRepository<BusinessSession, Long> {

    Optional<BusinessSession> findFirstByTruckIdAndIsActiveTrue(Long truckId);

    Optional<BusinessSession> findBySessionIdAndIsActiveTrue(Long sessionId);
}
