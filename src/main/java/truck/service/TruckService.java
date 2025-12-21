package truck.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import truck.dto.TruckDTO;
import truck.entity.Truck;
import truck.repository.TruckRepository;

@Service
public class TruckService { // 비즈니스 로직 + 트랜잭션 역할, 실질적 메서드 실행

    private final TruckRepository truckRepository;

    public TruckService(TruckRepository truckRepository) {
        this.truckRepository = truckRepository;
    }

    @Transactional
    public void patch_my_truck(Integer owner_id, TruckDTO req) {
        Truck truck = truckRepository.findByOwner_id(owner_id)
                .orElseThrow(() -> new IllegalArgumentException("TRUCK_NOT_FOUND"));

        if (req.getTruck_name() != null) {
            truck.setTruck_name(req.getTruck_name());
        }
        if (req.getDescription() != null) {
            truck.setDescription(req.getDescription());
        }
        if (req.getTruck_main_image() != null) {
            truck.setTruck_main_image(req.getTruck_main_image());
        }
        if (req.getCategory() != null) {
            truck.setCategory(req.getCategory());
        }
    }
}

