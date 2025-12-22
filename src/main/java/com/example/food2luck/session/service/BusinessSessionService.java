package com.example.food2luck.session.service;

import com.example.food2luck.session.dto.BusinessStartRequest;
import com.example.food2luck.session.entity.BusinessSession;
import com.example.food2luck.session.repository.BusinessSessionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class BusinessSessionService {

    private final BusinessSessionRepository sessionRepository;

    public BusinessSessionService(BusinessSessionRepository sessionRepository) {
        this.sessionRepository = sessionRepository;
    }

    public BusinessSession startBusiness(Long truckId, BusinessStartRequest req) {

        // 이미 영업 중이면 막기
        sessionRepository.findFirstByTruckIdAndIsActiveTrue(truckId)
                .ifPresent(s -> {
                    throw new IllegalStateException("이미 영업 중입니다.");
                });

        BusinessSession session = new BusinessSession(
                truckId,
                LocalDateTime.now(),
                null,
                req.latitude,
                req.longitude,
                true
        );

        return sessionRepository.save(session);
    }

    public void endBusiness(Long sessionId) {

        BusinessSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 세션입니다."));

        if (!Boolean.TRUE.equals(session.isActive)) {
            throw new IllegalStateException("이미 종료된 세션입니다.");
        }

        session.isActive = false;
        session.endTime = LocalDateTime.now();

        sessionRepository.save(session);
    }
}
