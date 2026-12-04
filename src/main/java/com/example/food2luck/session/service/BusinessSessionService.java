package com.example.food2luck.session.service;

import com.example.food2luck.order.entity.Order;
import com.example.food2luck.order.repository.OrderRepository;
import com.example.food2luck.session.dto.BusinessStartRequest;
import com.example.food2luck.session.entity.BusinessSession;
import com.example.food2luck.session.repository.BusinessSessionRepository;
import com.example.food2luck.truck.entity.Truck;
import com.example.food2luck.truck.repository.TruckRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class BusinessSessionService {

    private final BusinessSessionRepository sessionRepository;
    private final TruckRepository truckRepository;
    private final OrderRepository orderRepository;

    public BusinessSessionService(BusinessSessionRepository sessionRepository,
                                  TruckRepository truckRepository,
                                  OrderRepository orderRepository) {
        this.sessionRepository = sessionRepository;
        this.truckRepository = truckRepository;
        this.orderRepository = orderRepository;
    }

    private Truck myTruck(Long ownerId) {
        return truckRepository.findByOwnerId(ownerId)
                .orElseThrow(() -> new IllegalArgumentException("등록된 트럭이 없습니다. 사장님 회원가입을 먼저 해 주세요."));
    }

    /** "떴다!": opens a session at the owner's current spot. */
    @Transactional
    public BusinessSession startBusiness(Long ownerId, BusinessStartRequest req) {
        if (req == null || req.latitude == null || req.longitude == null) {
            throw new IllegalArgumentException("현재 위치를 알 수 없습니다. 위치 권한을 허용해 주세요.");
        }
        Truck truck = myTruck(ownerId);
        sessionRepository.findFirstByTruckIdAndIsActiveTrue(truck.getTruckId())
                .ifPresent(s -> {
                    throw new IllegalStateException("이미 영업 중입니다.");
                });

        truck.moveTo(req.latitude, req.longitude);
        truckRepository.save(truck);

        return sessionRepository.save(new BusinessSession(
                truck.getTruckId(), LocalDateTime.now(), null, req.latitude, req.longitude, true));
    }

    /** Ends the owner's open session. */
    @Transactional
    public void endBusiness(Long ownerId) {
        Truck truck = myTruck(ownerId);
        BusinessSession session = sessionRepository.findFirstByTruckIdAndIsActiveTrue(truck.getTruckId())
                .orElseThrow(() -> new IllegalStateException("영업 중이 아닙니다."));
        session.isActive = false;
        session.endTime = LocalDateTime.now();
        sessionRepository.save(session);
    }

    public Map<String, Object> current(Long ownerId) {
        Truck truck = myTruck(ownerId);
        Optional<BusinessSession> open = sessionRepository.findFirstByTruckIdAndIsActiveTrue(truck.getTruckId());
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("truck_id", truck.getTruckId());
        res.put("truck_name", truck.getTruckName());
        res.put("latitude", truck.getLatitude());
        res.put("longitude", truck.getLongitude());
        res.put("active", open.isPresent());
        open.ifPresent(s -> {
            res.put("session_id", s.sessionId);
            res.put("start_time", s.startTime);
            res.put("waiting_orders", orderRepository.countTicketsBySessionIdAndStatusIn(
                    s.sessionId, List.of(Order.Status.ORDERED, Order.Status.COOKING)));
        });
        return res;
    }
}
