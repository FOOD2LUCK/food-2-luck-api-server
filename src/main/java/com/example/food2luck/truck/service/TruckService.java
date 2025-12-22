package com.example.food2luck.truck.service;

import com.example.food2luck.truck.dto.TruckPatchRequest;
import com.example.food2luck.truck.entity.Truck;
import com.example.food2luck.truck.repository.TruckRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class TruckService {

    private final TruckRepository truckRepository;

    public TruckService(TruckRepository truckRepository) {
        this.truckRepository = truckRepository;
    }

    @Transactional
    public void updateMyTruck(Long ownerId, TruckPatchRequest req) {
        Truck truck = truckRepository.findByOwnerId(ownerId)
                .orElseThrow(() -> new IllegalArgumentException("내 트럭이 존재하지 않습니다."));

        truck.update(req.getTruckName(), req.getDescription(), req.getTruckMainImage());
        // @Transactional 이면 save() 없이도 UPDATE 반영됨
    }
}
