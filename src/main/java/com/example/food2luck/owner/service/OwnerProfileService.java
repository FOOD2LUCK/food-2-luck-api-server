package com.example.food2luck.owner.service;

import com.example.food2luck.owner.dto.OwnerProfileRequest;
import com.example.food2luck.owner.entity.OwnerProfile;
import com.example.food2luck.owner.entity.OwnerProfile.Category;
import com.example.food2luck.owner.repository.OwnerProfileRepository;
import com.example.food2luck.truck.entity.Truck;
import com.example.food2luck.truck.repository.TruckRepository;
import com.example.food2luck.user.entity.User;
import com.example.food2luck.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
public class OwnerProfileService {

    private final OwnerProfileRepository ownerRepo;
    private final TruckRepository truckRepo;
    private final UserRepository userRepo;

    public OwnerProfileService(OwnerProfileRepository ownerRepo,
                               TruckRepository truckRepo,
                               UserRepository userRepo) {
        this.ownerRepo = ownerRepo;
        this.truckRepo = truckRepo;
        this.userRepo = userRepo;
    }

    /** Signs a member up as an owner: saves the business profile and opens their truck. */
    @Transactional
    public Map<String, Long> register(Long userId, OwnerProfileRequest req) {
        if (req.truckName == null || req.truckName.isBlank()) {
            throw new IllegalArgumentException("상호명을 입력해 주세요.");
        }
        if (req.ownerName == null || req.ownerName.isBlank()) {
            throw new IllegalArgumentException("대표자명을 입력해 주세요.");
        }
        if (req.businessNumber == null || !req.businessNumber.replaceAll("[^0-9]", "").matches("\\d{10}")) {
            throw new IllegalArgumentException("사업자 등록번호 10자리를 입력해 주세요.");
        }
        if (ownerRepo.existsById(userId) || truckRepo.findByOwnerId(userId).isPresent()) {
            throw new IllegalStateException("이미 사장님으로 가입했어요.");
        }
        Category category = Category.from(req.category);

        User user = userRepo.findById(userId).orElseThrow();
        user.changeRole(User.Role.OWNER);
        userRepo.save(user);

        ownerRepo.save(new OwnerProfile(
                userId,
                req.truckName.trim(),
                req.ownerName.trim(),
                req.businessNumber,
                req.businessImage,
                category,
                true
        ));

        String description = (req.description == null || req.description.isBlank())
                ? "소개 미등록" : req.description.trim();
        Truck truck = truckRepo.save(new Truck(
                userId, req.truckName.trim(), description, null, category.getLabel()));
        return Map.of("truck_id", truck.getTruckId());
    }
}
