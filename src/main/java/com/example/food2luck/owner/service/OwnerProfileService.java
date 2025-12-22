package com.example.food2luck.owner.service;

import com.example.food2luck.owner.dto.OwnerProfileRequest;
import com.example.food2luck.owner.entity.OwnerProfile;
import com.example.food2luck.owner.repository.OwnerProfileRepository;
import com.example.food2luck.truck.entity.Truck;
import com.example.food2luck.truck.repository.TruckRepository;
import org.springframework.stereotype.Service;

@Service
public class OwnerProfileService {

    private final OwnerProfileRepository ownerRepo;
    private final TruckRepository truckRepo;

    public OwnerProfileService(OwnerProfileRepository ownerRepo,
                               TruckRepository truckRepo) {
        this.ownerRepo = ownerRepo;
        this.truckRepo = truckRepo;
    }

    public void register(Long userId, OwnerProfileRequest req) {

        OwnerProfile profile = new OwnerProfile(
                userId,
                req.truckName,
                req.ownerName,
                req.businessNumber,
                req.businessImage,
                req.category,
                true
        );
        ownerRepo.save(profile);

        Truck truck = new Truck(
                userId,
                req.truckName,
                "소개 미등록",
                req.businessImage,
                req.category.name()
        );
        truckRepo.save(truck);
    }
}
