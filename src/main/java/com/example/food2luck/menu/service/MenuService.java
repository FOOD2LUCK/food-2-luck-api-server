package com.example.food2luck.menu.service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.food2luck.menu.dto.MenuItemResponse;
import com.example.food2luck.menu.dto.MenuNearbyResponse;
import com.example.food2luck.menu.dto.TruckMenuGroupResponse;
import com.example.food2luck.menu.entity.Menu;
import com.example.food2luck.menu.repository.MenuRepository;
import com.example.food2luck.truck.entity.Truck;
import com.example.food2luck.truck.repository.TruckRepository;
import com.example.food2luck.util.DistanceUtil;

@Service
public class MenuService {

    private final TruckRepository truckRepository;
    private final MenuRepository menuRepository;

    public MenuService(TruckRepository truckRepository,
                       MenuRepository menuRepository) {
        this.truckRepository = truckRepository;
        this.menuRepository = menuRepository;
    }

    public MenuNearbyResponse getNearbyMenus(double lat, double lon, double radiusKm) {

        // 1. 모든 트럭 조회
        List<Truck> allTrucks = truckRepository.findAll();

        // 2. 거리 계산 + 반경 필터
        List<TruckDistance> nearbyTrucks = allTrucks.stream()
                .map(truck -> new TruckDistance(
                        truck,
                        DistanceUtil.calculate(
                                lat, lon,
                                truck.getLatitude(),
                                truck.getLongitude()
                        )
                ))
                .filter(td -> td.distance <= radiusKm)
                .sorted(Comparator.comparingDouble(td -> td.distance))
                .toList();

        // 반경 내 트럭 없음
        if (nearbyTrucks.isEmpty()) {
            return MenuNearbyResponse.empty(lat, lon, radiusKm);
        }

        // 3. truckId 리스트
        List<Long> truckIds = nearbyTrucks.stream()
                .map(td -> td.truck.getTruckId())
                .toList();

        // 4. 메뉴 조회
        List<Menu> menus = menuRepository.findByTruckIdIn(truckIds);

        // 5. Menu → MenuItemResponse 변환 + truckId 기준 그룹핑
        Map<Long, List<MenuItemResponse>> menuMap =
                menus.stream()
                        .map(m -> new MenuItemResponse(
                                m.truckId,
                                m.menuId,
                                m.menuName,
                                m.price,
                                m.menuImage,
                                m.isAvailable
                        ))
                        .collect(Collectors.groupingBy(m -> m.truckId));

        // 6. 트럭별 응답 조립
        List<TruckMenuGroupResponse> truckResponses =
                nearbyTrucks.stream()
                        .map(td -> new TruckMenuGroupResponse(
                                td.truck.getTruckId(),
                                td.truck.getTruckName(),
                                td.distance,
                                menuMap.getOrDefault(td.truck.getTruckId(), List.of())
                        ))
                        .toList();

        // 7. 최종 응답
        return new MenuNearbyResponse(
                new MenuNearbyResponse.Center(lat, lon),
                radiusKm,
                truckResponses
        );
    }

    // ===== 내부 클래스 =====
    private static class TruckDistance {
        Truck truck;
        double distance;

        TruckDistance(Truck truck, double distance) {
            this.truck = truck;
            this.distance = distance;
        }
    }
}
