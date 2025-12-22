package com.example.food2luck.order.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.food2luck.inventory.entity.Inventory;
import com.example.food2luck.inventory.repository.InventoryRepository;
import com.example.food2luck.menu.entity.Menu;
import com.example.food2luck.menu.repository.MenuRepository;
import com.example.food2luck.order.dto.OrderCreateRequest;
import com.example.food2luck.order.dto.OrderCreateResponse;
import com.example.food2luck.order.dto.OrderEtaResponse;
import com.example.food2luck.order.dto.OrderQueueResponse;
import com.example.food2luck.order.dto.OrderStatusUpdateRequest;
import com.example.food2luck.order.dto.OrderStatusUpdateResponse;
import com.example.food2luck.order.dto.OrderTicketResponse;
import com.example.food2luck.order.entity.Order;
import com.example.food2luck.order.entity.OrderOption;
import com.example.food2luck.order.repository.OrderOptionRepository;
import com.example.food2luck.order.repository.OrderRepository;
import com.example.food2luck.session.entity.BusinessSession;
import com.example.food2luck.session.repository.BusinessSessionRepository;


@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderOptionRepository orderOptionRepository;
    private final BusinessSessionRepository businessSessionRepository;
    private final MenuRepository menuRepository;
    private final InventoryRepository inventoryRepository;

    public OrderService(OrderRepository orderRepository,
                        OrderOptionRepository orderOptionRepository,
                        BusinessSessionRepository businessSessionRepository,
                        MenuRepository menuRepository,
                        InventoryRepository inventoryRepository) {
        this.orderRepository = orderRepository;
        this.orderOptionRepository = orderOptionRepository;
        this.businessSessionRepository = businessSessionRepository;
        this.menuRepository = menuRepository;
        this.inventoryRepository = inventoryRepository;
    }

    @Transactional
    public OrderCreateResponse createOrder(OrderCreateRequest req, Long userIdOrNull) {

        int quantity = (req.quantity == null) ? 1 : req.quantity;
        if (quantity <= 0) throw new IllegalArgumentException("quantity는 1 이상이어야 합니다.");

        // 0) 기본 검증
        if (req.sessionId == null) throw new IllegalArgumentException("session_id는 필수입니다.");
        if (req.menuId == null) throw new IllegalArgumentException("menu_id는 필수입니다.");

        List<OrderCreateRequest.OptionSelection> options =
                (req.options == null) ? List.of() : req.options;

        // 옵션 형식 최소 검증(존재 여부/정합성 검증은 MVP에서 생략)
        for (var opt : options) {
            if (opt.optionGroupId == null || opt.optionItemId == null) {
                throw new IllegalArgumentException("options의 option_group_id, option_item_id는 필수입니다.");
            }
        }

        // 1) 세션 유효성(활성)
        BusinessSession session = businessSessionRepository
                .findBySessionIdAndIsActiveTrue(req.sessionId)
                .orElseThrow(() -> new IllegalArgumentException("유효하지 않은 세션입니다."));

        // 2) 메뉴 존재 + 세션 트럭 소속 메뉴인지
        Menu menu = menuRepository.findById(req.menuId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 메뉴입니다."));

        if (!menu.truckId.equals(session.truckId)) {
            throw new IllegalArgumentException("해당 세션의 트럭 메뉴가 아닙니다.");
        }

        if (!menu.isAvailable) {
            throw new IllegalArgumentException("현재 판매 중지된 메뉴입니다.");
        }

        // 3) 재고 확인 + 차감
        Inventory inventory = inventoryRepository.findById(menu.menuId)
                .orElseThrow(() -> new IllegalArgumentException("재고 정보가 없습니다."));

        if (!inventory.isAvailable || inventory.stockQuantity < quantity) {
                throw new IllegalArgumentException("재고가 부족합니다.");
        }

        inventory.stockQuantity -= quantity;
        inventory.isAvailable = inventory.stockQuantity > 0;
        inventory.updatedAt = LocalDateTime.now();
        inventoryRepository.save(inventory);

        // 4) display_number 발급 (MVP: session별 주문수 + 1)
        int displayNumber = orderRepository.countBySessionId(req.sessionId) + 1;

        // 5) 주문 저장
        boolean isGuest = (userIdOrNull == null);
        Order order = new Order(
                req.sessionId,
                req.menuId,
                userIdOrNull,              // 로그인 전이면 null
                Order.Status.ORDERED,
                displayNumber,
                isGuest,
                quantity
        );

        Order saved = orderRepository.save(order);

        // 6) 주문 옵션 저장 (N개)
        for (var opt : options) {
            orderOptionRepository.save(new OrderOption(
                    saved.getOrderId(),
                    opt.optionGroupId,
                    opt.optionItemId
            ));
        }

        return new OrderCreateResponse(
                saved.getOrderId(),
                saved.getDisplayNumber(),
                saved.getStatus()
        );
    }

    public OrderTicketResponse getOrderTicket(Long orderId) {

        // 1) 주문 조회
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 주문입니다."));

        // 2) 대기 상태 정의
        List<Order.Status> waitingStatuses = List.of(
                Order.Status.ORDERED,
                Order.Status.COOKING
        );

        // 3) queue_position 계산
        int queuePosition =
                orderRepository.countBySessionIdAndStatusInAndCreatedAtBefore(
                        order.getSessionId(),
                        waitingStatuses,
                        order.getCreatedAt()
                );

        // 4) 응답
        return new OrderTicketResponse(
                order.getOrderId(),
                order.getDisplayNumber(),
                order.getStatus(),
                queuePosition
        );
    }

    public OrderQueueResponse getOrderQueue(Long sessionId) {

        if (sessionId == null) {
            throw new IllegalArgumentException("session_id는 필수입니다.");
        }

        // 1) 대기 상태 정의
        List<Order.Status> waitingStatuses = List.of(
                Order.Status.ORDERED,
                Order.Status.COOKING
        );

        // 2) 주문 조회 (대기열)
        List<Order> orders =
                orderRepository.findBySessionIdAndStatusInOrderByCreatedAtAsc(
                        sessionId,
                        waitingStatuses
                );

        if (orders.isEmpty()) {
            return new OrderQueueResponse(List.of());
        }

        // 3) menu_id → Menu 매핑
        List<Long> menuIds = orders.stream()
                .map(Order::getMenuId)
                .distinct()
                .toList();

        Map<Long, Menu> menuMap =
                menuRepository.findAllById(menuIds)
                        .stream()
                        .collect(Collectors.toMap(m -> m.menuId, m -> m));

        // 4) 옵션 조회 (order_id 기준)
        List<Long> orderIds = orders.stream()
                .map(Order::getOrderId)
                .toList();

        Map<Long, List<OrderQueueResponse.OptionSummary>> optionMap =
                orderOptionRepository.findByOrderIdIn(orderIds)
                        .stream()
                        .collect(Collectors.groupingBy(
                                OrderOption::getOrderId,
                                Collectors.mapping(
                                        o -> new OrderQueueResponse.OptionSummary(
                                                o.getOptionGroupId(),
                                                o.getOptionItemId()
                                        ),
                                        Collectors.toList()
                                )
                        ));

        // 5) 응답 조립
        List<OrderQueueResponse.OrderSummary> result =
                orders.stream()
                        .map(o -> {
                                Menu menu = menuMap.get(o.getMenuId());
                                int basePrice = menu.price;
                                int quantity = o.getQuantity();               
                                int totalPrice = basePrice * quantity;        

                                return new OrderQueueResponse.OrderSummary(
                                        o.getOrderId(),
                                        o.getDisplayNumber(),
                                        menu.menuName,
                                        optionMap.getOrDefault(o.getOrderId(), List.of()),
                                        o.getStatus().name(),
                                        basePrice,
                                        totalPrice,
                                        quantity                              
                                );
                        })
                        .toList();

        return new OrderQueueResponse(result);
    }


    @Transactional
    public OrderStatusUpdateResponse updateOrderStatus(Long orderId, OrderStatusUpdateRequest req) {

        if (orderId == null) throw new IllegalArgumentException("order_id는 필수입니다.");
        if (req == null || req.status == null || req.status.isBlank()) {
                throw new IllegalArgumentException("status는 필수입니다.");
        }

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 주문입니다."));

        Order.Status newStatus;
        try {
                newStatus = Order.Status.valueOf(req.status);
        } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("status 값이 올바르지 않습니다. (ORDERED/COOKING/DONE/CANCEL)");
        }

        Order.Status cur = order.getStatus();

        // DONE/CANCEL은 종결 상태로 간주: 이후 변경 불가
        if (cur == Order.Status.DONE || cur == Order.Status.CANCEL) {
                throw new IllegalArgumentException("이미 종료된 주문은 상태를 변경할 수 없습니다.");
        }

        // ORDERED -> COOKING/DONE/CANCEL 허용
        // COOKING -> DONE/CANCEL 허용
        boolean allowed =
                (cur == Order.Status.ORDERED && (newStatus == Order.Status.COOKING || newStatus == Order.Status.DONE || newStatus == Order.Status.CANCEL))
                || (cur == Order.Status.COOKING && (newStatus == Order.Status.DONE || newStatus == Order.Status.CANCEL));

        if (!allowed) {
                throw new IllegalArgumentException("허용되지 않는 상태 변경입니다.");
        }

        order.updateStatus(newStatus);
        Order saved = orderRepository.save(order);

        return new OrderStatusUpdateResponse(saved.getOrderId(), saved.getStatus());
    }

    public OrderEtaResponse getOrderEta(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 주문입니다."));

        // 완료/취소 주문은 남은 시간 0분
        if (order.getStatus() == Order.Status.DONE || order.getStatus() == Order.Status.CANCEL) {
                return new OrderEtaResponse(order.getOrderId(), 0);
        }

        int menuCount = order.getQuantity();

        // 메뉴당 6분
        int minutesPerMenu = 6;

        int estimatedAt = menuCount * minutesPerMenu;

        return new OrderEtaResponse(order.getOrderId(), estimatedAt);
    }

}
