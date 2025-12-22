package com.example.food2luck.menu.service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.food2luck.inventory.entity.Inventory;
import com.example.food2luck.inventory.repository.InventoryRepository;
import com.example.food2luck.menu.dto.MenuCreateRequest;
import com.example.food2luck.menu.dto.MenuCreateResponse;
import com.example.food2luck.menu.dto.MenuItemResponse;
import com.example.food2luck.menu.dto.MenuNearbyResponse;
import com.example.food2luck.menu.dto.TruckMenuGroupResponse;
import com.example.food2luck.menu.entity.Menu;
import com.example.food2luck.menu.repository.MenuRepository;
import com.example.food2luck.session.entity.BusinessSession;
import com.example.food2luck.truck.dto.TruckDetailResponse;
import com.example.food2luck.truck.entity.Truck;
import com.example.food2luck.truck.repository.TruckRepository;
import com.example.food2luck.session.repository.BusinessSessionRepository;
import com.example.food2luck.util.DistanceUtil;
import com.fasterxml.jackson.annotation.JsonProperty;

@Service
public class MenuService {

    private final TruckRepository truckRepository;
    private final MenuRepository menuRepository;
    private final BusinessSessionRepository businessSessionRepository; 
    private final InventoryRepository inventoryRepository;

    public MenuService(TruckRepository truckRepository,
                       MenuRepository menuRepository,
                       BusinessSessionRepository businessSessionRepository, 
                       InventoryRepository inventoryRepository) {
        this.truckRepository = truckRepository;
        this.menuRepository = menuRepository;
        this.businessSessionRepository = businessSessionRepository;
        this.inventoryRepository = inventoryRepository;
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

    public List<MenuItemResponse> getMenusByTruck(Long truckId) {
        return menuRepository.findByTruckId(truckId)
                .stream()
                .map(m -> new MenuItemResponse(
                        m.truckId,
                        m.menuId,
                        m.menuName,
                        m.price,
                        m.menuImage,
                        m.isAvailable
                ))
                .toList();
    }
    public TruckDetailResponse getMenusBySession(Long sessionId) {

        BusinessSession session =
                businessSessionRepository.findBySessionIdAndIsActiveTrue(sessionId)
                        .orElseThrow(() -> new IllegalArgumentException("유효하지 않은 QR 세션입니다."));

        Truck truck = truckRepository.findById(session.truckId)
                .orElseThrow(() -> new IllegalArgumentException("트럭 정보를 찾을 수 없습니다."));

        List<MenuItemResponse> menus =
                menuRepository.findByTruckId(truck.getTruckId())
                        .stream()
                        .map(m -> new MenuItemResponse(
                                m.truckId,
                                m.menuId,
                                m.menuName,
                                m.price,
                                m.menuImage,
                                m.isAvailable
                        ))
                        .toList();

        return new TruckDetailResponse(
                new TruckDetailResponse.TruckInfo(truck),
                menus
        );
    }

    @Transactional
    public MenuCreateResponse createMenu(MenuCreateRequest req) {

        if (req.truckId == null) throw new IllegalArgumentException("truck_id는 필수입니다.");
        if (req.menuName == null || req.menuName.isBlank()) throw new IllegalArgumentException("menu_name은 필수입니다.");
        if (req.price < 0) throw new IllegalArgumentException("price는 0 이상이어야 합니다.");
        if (req.stockQuantity == null) throw new IllegalArgumentException("stock_quantity는 필수입니다.");
        if (req.stockQuantity < 0) throw new IllegalArgumentException("stock_quantity는 0 이상이어야 합니다.");

        if (!truckRepository.existsById(req.truckId)) {
                throw new IllegalArgumentException("존재하지 않는 트럭입니다.");
        }

        boolean menuAvailable = (req.isAvailable == null) ? true : req.isAvailable;
        LocalDateTime now = LocalDateTime.now();

        // 1) MENU 저장
        Menu menu = new Menu(
                req.truckId,
                req.menuName,
                req.price,
                req.description,
                req.menuImage,
                menuAvailable,
                now
        );

        Menu savedMenu = menuRepository.save(menu);

        // 2) INVENTORY 저장 (재고 기반 is_available 계산)
        boolean inventoryAvailable = req.stockQuantity > 0;

        Inventory inventory = new Inventory(
                savedMenu.menuId,
                req.stockQuantity,
                inventoryAvailable,
                now
        );

        inventoryRepository.save(inventory);

        return new MenuCreateResponse(savedMenu.menuId);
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
