package com.example.food2luck.truck.service;

import com.example.food2luck.inventory.entity.Inventory;
import com.example.food2luck.inventory.repository.InventoryRepository;
import com.example.food2luck.menu.entity.Menu;
import com.example.food2luck.menu.repository.MenuRepository;
import com.example.food2luck.option.entity.OptionGroup;
import com.example.food2luck.option.entity.OptionItem;
import com.example.food2luck.option.repository.OptionGroupRepository;
import com.example.food2luck.option.repository.OptionItemRepository;
import com.example.food2luck.truck.dto.TruckPatchRequest;
import com.example.food2luck.truck.dto.TruckPublicDetailResponse;
import com.example.food2luck.truck.entity.Truck;
import com.example.food2luck.truck.repository.TruckRepository;
import jakarta.transaction.Transactional;

import java.util.stream.Collectors;
import java.util.Map;
import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class TruckService {

    private final TruckRepository truckRepository;
    private final MenuRepository menuRepository;
    private final InventoryRepository inventoryRepository;
    private final OptionItemRepository optionItemRepository;
    private final OptionGroupRepository optionGroupRepository;

    public TruckService(TruckRepository truckRepository, 
        MenuRepository menuRepository, 
        InventoryRepository inventoryRepository, 
        OptionItemRepository optionItemRepository, 
        OptionGroupRepository optionGroupRepository) {
        this.truckRepository = truckRepository;
        this.menuRepository = menuRepository;
        this.inventoryRepository = inventoryRepository;
        this.optionItemRepository = optionItemRepository;
        this.optionGroupRepository = optionGroupRepository;
    }

    @Transactional
    public void updateMyTruck(Long ownerId, TruckPatchRequest req) {
        Truck truck = truckRepository.findByOwnerId(ownerId)
                .orElseThrow(() -> new IllegalArgumentException("내 트럭이 존재하지 않습니다."));

        truck.update(req.getTruckName(), req.getDescription(), req.getTruckMainImage());
        // @Transactional 이면 save() 없이도 UPDATE 반영됨
    }

    public TruckPublicDetailResponse getTruckPublicDetail(Long truckId) {

        Truck truck = truckRepository.findById(truckId)
                .orElseThrow(() -> new IllegalArgumentException("트럭이 없습니다."));

        List<Menu> menus = menuRepository.findByTruckId(truckId);

        List<Long> menuIds = menus.stream().map(m -> m.menuId).toList();

        // inventory
        Map<Long, Inventory> invMap = inventoryRepository.findAllById(menuIds)
                .stream().collect(Collectors.toMap(i -> i.menuId, i -> i));

        // option groups
        List<OptionGroup> groups = optionGroupRepository.findByMenuIdIn(menuIds);
        List<Long> groupIds = groups.stream().map(g -> g.getOptionGroupId()).toList();

        // option items
        List<OptionItem> items = optionItemRepository.findByOptionGroupIdIn(groupIds);

        Map<Long, List<TruckPublicDetailResponse.OptionItemInfo>> itemMap =
                items.stream().collect(Collectors.groupingBy(
                        OptionItem::getOptionGroupId,
                        Collectors.mapping(i -> new TruckPublicDetailResponse.OptionItemInfo(i.getOptionItemId(), i.getItemText()),
                                Collectors.toList())
                ));

        Map<Long, List<TruckPublicDetailResponse.OptionGroupInfo>> groupMap =
                groups.stream().collect(Collectors.groupingBy(
                        OptionGroup::getMenuId,
                        Collectors.mapping(g -> new TruckPublicDetailResponse.OptionGroupInfo(
                                g.getOptionGroupId(), g.getTitle(), g.getIsRequired(),
                                itemMap.getOrDefault(g.getOptionGroupId(), List.of())
                        ), Collectors.toList())
                ));

        List<TruckPublicDetailResponse.MenuInfo> menuInfos =
                menus.stream().map(m -> {
                    Inventory inv = invMap.get(m.menuId);
                    TruckPublicDetailResponse.InventoryInfo invInfo =
                            (inv == null) ? new TruckPublicDetailResponse.InventoryInfo(0, false)
                                    : new TruckPublicDetailResponse.InventoryInfo(inv.stockQuantity, inv.isAvailable);

                    return new TruckPublicDetailResponse.MenuInfo(
                            m.menuId, m.menuName, m.price, m.menuImage, m.isAvailable,
                            invInfo,
                            groupMap.getOrDefault(m.menuId, List.of())
                    );
                }).toList();

        TruckPublicDetailResponse.TruckInfo truckInfo =
                new TruckPublicDetailResponse.TruckInfo(
                        truck.getTruckId(),
                        truck.getTruckName(),
                        truck.getDescription(),
                        truck.getTruckMainImage(),
                        truck.getCategory()
                );

        return new TruckPublicDetailResponse(truckInfo, menuInfos);
    }

    public TruckPublicDetailResponse getTruckDetailForOwner(Long ownerId) {

        Truck truck = truckRepository.findByOwnerId(ownerId)
                .orElseThrow(() -> new IllegalArgumentException("해당 사장님의 트럭이 없습니다."));

        return getTruckPublicDetail(truck.getTruckId());
    }



}
