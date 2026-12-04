package com.example.food2luck.truck.service;

import com.example.food2luck.common.web.ForbiddenException;
import com.example.food2luck.inventory.entity.Inventory;
import com.example.food2luck.inventory.repository.InventoryRepository;
import com.example.food2luck.menu.entity.Menu;
import com.example.food2luck.menu.repository.MenuRepository;
import com.example.food2luck.option.entity.OptionGroup;
import com.example.food2luck.option.entity.OptionItem;
import com.example.food2luck.option.repository.OptionGroupRepository;
import com.example.food2luck.option.repository.OptionItemRepository;
import com.example.food2luck.truck.dto.TruckCard;
import com.example.food2luck.truck.dto.TruckPatchRequest;
import com.example.food2luck.truck.dto.TruckPublicDetailResponse;
import com.example.food2luck.truck.entity.Truck;
import com.example.food2luck.truck.repository.TruckRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TruckService {

    private final TruckRepository truckRepository;
    private final MenuRepository menuRepository;
    private final InventoryRepository inventoryRepository;
    private final OptionItemRepository optionItemRepository;
    private final OptionGroupRepository optionGroupRepository;
    private final TruckCardAssembler cards;

    public TruckService(TruckRepository truckRepository,
                        MenuRepository menuRepository,
                        InventoryRepository inventoryRepository,
                        OptionItemRepository optionItemRepository,
                        OptionGroupRepository optionGroupRepository,
                        TruckCardAssembler cards) {
        this.truckRepository = truckRepository;
        this.menuRepository = menuRepository;
        this.inventoryRepository = inventoryRepository;
        this.optionItemRepository = optionItemRepository;
        this.optionGroupRepository = optionGroupRepository;
        this.cards = cards;
    }

    public Truck myTruck(Long ownerId) {
        return truckRepository.findByOwnerId(ownerId)
                .orElseThrow(() -> new ForbiddenException("사장님 회원가입을 먼저 해 주세요."));
    }

    @Transactional
    public void updateMyTruck(Long ownerId, TruckPatchRequest req) {
        Truck truck = myTruck(ownerId);
        truck.update(req.getTruckName(), req.getDescription(), req.getTruckMainImage());
        truckRepository.save(truck);
    }

    /**
     * Trucks around the customer: open trucks first, then by distance.
     * Trucks that have never shared a location are left out.
     */
    public List<TruckCard> nearby(double lat, double lng, double radiusKm, Long userIdOrNull) {
        return truckRepository.findAll().stream()
                .map(t -> cards.toCard(t, lat, lng, userIdOrNull))
                .filter(c -> c.distanceKm != null && c.distanceKm <= radiusKm)
                .sorted(Comparator.comparing((TruckCard c) -> !c.isActive).thenComparing(c -> c.distanceKm))
                .toList();
    }

    public TruckPublicDetailResponse getTruckPublicDetail(Long truckId, Long userIdOrNull) {
        Truck truck = truckRepository.findById(truckId)
                .orElseThrow(() -> new IllegalArgumentException("트럭이 없습니다."));

        List<Menu> menus = menuRepository.findByTruckId(truckId);
        menus.sort(Comparator.comparing(m -> m.menuId));
        List<Long> menuIds = menus.stream().map(m -> m.menuId).toList();

        Map<Long, Inventory> invMap = inventoryRepository.findAllById(menuIds)
                .stream().collect(Collectors.toMap(i -> i.menuId, i -> i));

        List<OptionGroup> groups = optionGroupRepository.findByMenuIdIn(menuIds);
        List<Long> groupIds = groups.stream().map(OptionGroup::getOptionGroupId).toList();
        List<OptionItem> items = optionItemRepository.findByOptionGroupIdIn(groupIds);

        Map<Long, List<TruckPublicDetailResponse.OptionItemInfo>> itemMap = items.stream().collect(
                Collectors.groupingBy(OptionItem::getOptionGroupId, Collectors.mapping(
                        i -> new TruckPublicDetailResponse.OptionItemInfo(i.getOptionItemId(), i.getItemText()),
                        Collectors.toList())));

        Map<Long, List<TruckPublicDetailResponse.OptionGroupInfo>> groupMap = groups.stream().collect(
                Collectors.groupingBy(OptionGroup::getMenuId, Collectors.mapping(
                        g -> new TruckPublicDetailResponse.OptionGroupInfo(
                                g.getOptionGroupId(), g.getTitle(), g.getIsRequired(),
                                itemMap.getOrDefault(g.getOptionGroupId(), List.of())),
                        Collectors.toList())));

        List<TruckPublicDetailResponse.MenuInfo> menuInfos = menus.stream().map(m -> {
            Inventory inv = invMap.get(m.menuId);
            var invInfo = inv == null
                    ? new TruckPublicDetailResponse.InventoryInfo(0, false)
                    : new TruckPublicDetailResponse.InventoryInfo(inv.stockQuantity, inv.isAvailable);
            var info = new TruckPublicDetailResponse.MenuInfo(
                    m.menuId, m.menuName, m.price, m.menuImage, m.isAvailable, invInfo,
                    groupMap.getOrDefault(m.menuId, List.of()));
            info.description = m.description;
            return info;
        }).toList();

        return new TruckPublicDetailResponse(cards.toCard(truck, null, null, userIdOrNull), menuInfos);
    }

    public TruckPublicDetailResponse getTruckDetailForOwner(Long ownerId) {
        return getTruckPublicDetail(myTruck(ownerId).getTruckId(), ownerId);
    }
}
