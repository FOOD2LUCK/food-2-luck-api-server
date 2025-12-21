package truck.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import truck.dto.PatchTruck;
import truck.service.TruckService;

@RestController
@RequestMapping("/trucks")
public class TruckController { // 엔드포인트 구현

    private final TruckService truckService;

    public TruckController(TruckService truckService) {
        this.truckService = truckService;
    }

    @PatchMapping
    public ResponseEntity<Void> patch_my_truck(
            @RequestBody PatchTruck req
    ) {
        Integer owner_id = 1; // TODO: 인증 적용 시 토큰에서 추출
        truckService.patch_my_truck(owner_id, req);
        return ResponseEntity.noContent().build();
    }
}

