package com.example.food2luck.order.service;

import com.example.food2luck.common.web.ForbiddenException;
import com.example.food2luck.inventory.entity.Inventory;
import com.example.food2luck.inventory.repository.InventoryRepository;
import com.example.food2luck.menu.entity.Menu;
import com.example.food2luck.menu.repository.MenuRepository;
import com.example.food2luck.order.dto.*;
import com.example.food2luck.order.entity.Order;
import com.example.food2luck.order.entity.OrderOption;
import com.example.food2luck.order.repository.OrderOptionRepository;
import com.example.food2luck.order.repository.OrderRepository;
import com.example.food2luck.session.entity.BusinessSession;
import com.example.food2luck.session.repository.BusinessSessionRepository;
import com.example.food2luck.truck.entity.Truck;
import com.example.food2luck.truck.repository.TruckRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private static final List<Order.Status> WAITING = List.of(Order.Status.ORDERED, Order.Status.COOKING);
    /** Rough cooking time per item, for the ETA. */
    private static final int MINUTES_PER_ITEM = 3;

    private final OrderRepository orderRepository;
    private final OrderOptionRepository orderOptionRepository;
    private final BusinessSessionRepository businessSessionRepository;
    private final MenuRepository menuRepository;
    private final InventoryRepository inventoryRepository;
    private final TruckRepository truckRepository;

    public OrderService(OrderRepository orderRepository,
                        OrderOptionRepository orderOptionRepository,
                        BusinessSessionRepository businessSessionRepository,
                        MenuRepository menuRepository,
                        InventoryRepository inventoryRepository,
                        TruckRepository truckRepository) {
        this.orderRepository = orderRepository;
        this.orderOptionRepository = orderOptionRepository;
        this.businessSessionRepository = businessSessionRepository;
        this.menuRepository = menuRepository;
        this.inventoryRepository = inventoryRepository;
        this.truckRepository = truckRepository;
    }

    /** One menu, one ticket. */
    @Transactional
    public OrderCreateResponse createOrder(OrderCreateRequest req, Long userIdOrNull) {
        CartOrderRequest cart = new CartOrderRequest();
        cart.sessionId = req.sessionId;
        CartOrderRequest.Item item = new CartOrderRequest.Item();
        item.menuId = req.menuId;
        item.quantity = req.quantity;
        item.options = req.options;
        cart.items = List.of(item);
        OrderTicketResponse ticket = createCartOrder(cart, userIdOrNull);
        return new OrderCreateResponse(ticket.orderId, ticket.displayNumber, ticket.status);
    }

    /** Several menus under one ticket number. Checks and takes stock for every line. */
    @Transactional
    public OrderTicketResponse createCartOrder(CartOrderRequest req, Long userIdOrNull) {
        if (req.sessionId == null) throw new IllegalArgumentException("session_id는 필수입니다.");
        if (req.items == null || req.items.isEmpty()) throw new IllegalArgumentException("주문할 메뉴를 담아 주세요.");

        BusinessSession session = businessSessionRepository.findBySessionIdAndIsActiveTrue(req.sessionId)
                .orElseThrow(() -> new IllegalArgumentException("지금은 영업 중이 아니라 주문할 수 없어요."));

        int displayNumber = orderRepository.findMaxDisplayNumber(req.sessionId) + 1;
        boolean isGuest = userIdOrNull == null;
        Long firstOrderId = null;

        for (CartOrderRequest.Item item : req.items) {
            int quantity = item.quantity == null ? 1 : item.quantity;
            if (quantity <= 0) throw new IllegalArgumentException("수량은 1개 이상이어야 합니다.");
            if (item.menuId == null) throw new IllegalArgumentException("menu_id는 필수입니다.");

            Menu menu = menuRepository.findById(item.menuId)
                    .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 메뉴입니다."));
            if (!menu.truckId.equals(session.truckId)) {
                throw new IllegalArgumentException("이 트럭의 메뉴가 아닙니다.");
            }
            if (!menu.isAvailable) {
                throw new IllegalArgumentException(menu.menuName + "은(는) 지금 판매하지 않아요.");
            }

            Inventory inventory = inventoryRepository.findById(menu.menuId)
                    .orElseThrow(() -> new IllegalArgumentException("재고 정보가 없습니다."));
            if (!inventory.isAvailable || inventory.stockQuantity < quantity) {
                throw new IllegalArgumentException(menu.menuName + " 재고가 부족해요. (남은 수량 " + inventory.stockQuantity + "개)");
            }
            inventory.stockQuantity -= quantity;
            inventory.isAvailable = inventory.stockQuantity > 0;
            inventory.updatedAt = LocalDateTime.now();
            inventoryRepository.save(inventory);

            Order saved = orderRepository.save(new Order(
                    req.sessionId, menu.menuId, userIdOrNull, Order.Status.ORDERED, displayNumber, isGuest, quantity));
            if (firstOrderId == null) firstOrderId = saved.getOrderId();

            List<OrderCreateRequest.OptionSelection> options = item.options == null ? List.of() : item.options;
            for (var opt : options) {
                if (opt.optionGroupId == null || opt.optionItemId == null) {
                    throw new IllegalArgumentException("options의 option_group_id, option_item_id는 필수입니다.");
                }
                orderOptionRepository.save(new OrderOption(saved.getOrderId(), opt.optionGroupId, opt.optionItemId));
            }
        }
        return getOrderTicket(firstOrderId);
    }

    /** The ticket that this order line belongs to, with its place in the queue. */
    public OrderTicketResponse getOrderTicket(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 주문입니다."));
        List<Order> lines = orderRepository.findBySessionIdAndDisplayNumber(order.getSessionId(), order.getDisplayNumber());
        OrderTicketResponse ticket = toTicket(lines, menusOf(lines));

        BusinessSession session = businessSessionRepository.findById(order.getSessionId()).orElseThrow();
        ticket.truckId = session.truckId;
        ticket.truckName = truckRepository.findById(session.truckId).map(Truck::getTruckName).orElse(null);

        if (WAITING.contains(ticket.status)) {
            List<Order> ahead = orderRepository.findBySessionIdAndStatusInAndCreatedAtBefore(
                    order.getSessionId(), WAITING,
                    lines.stream().map(Order::getCreatedAt).min(Comparator.naturalOrder()).orElseThrow());
            ticket.queuePosition = (int) ahead.stream().map(Order::getDisplayNumber)
                    .filter(n -> !n.equals(order.getDisplayNumber())).distinct().count();
            int itemsAhead = ahead.stream().mapToInt(Order::getQuantity).sum();
            int mine = lines.stream().filter(o -> WAITING.contains(o.getStatus())).mapToInt(Order::getQuantity).sum();
            ticket.estimatedMinutes = (itemsAhead + mine) * MINUTES_PER_ITEM;
        } else {
            ticket.queuePosition = 0;
            ticket.estimatedMinutes = 0;
        }
        return ticket;
    }

    public Map<String, Object> getOrderEta(Long orderId) {
        OrderTicketResponse t = getOrderTicket(orderId);
        return Map.of("order_id", orderId, "estimated_at", t.estimatedMinutes);
    }

    /** Waiting orders for the owner's session; the owner's open session when none is given. */
    public OrderQueueResponse getOrderQueue(Long ownerId, Long sessionIdOrNull) {
        Truck truck = truckRepository.findByOwnerId(ownerId)
                .orElseThrow(() -> new ForbiddenException("사장님만 주문을 볼 수 있어요."));
        BusinessSession session = sessionIdOrNull == null
                ? businessSessionRepository.findFirstByTruckIdAndIsActiveTrue(truck.getTruckId()).orElse(null)
                : businessSessionRepository.findById(sessionIdOrNull)
                        .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 세션입니다."));
        if (session == null) return new OrderQueueResponse(null, List.of(), List.of());
        if (!session.truckId.equals(truck.getTruckId())) throw new ForbiddenException("내 트럭의 주문이 아닙니다.");

        List<Order> orders = orderRepository.findBySessionIdAndStatusInOrderByCreatedAtAsc(session.sessionId, WAITING);
        Map<Long, Menu> menuMap = menusOf(orders);

        Map<Long, List<OrderQueueResponse.OptionSummary>> optionMap = orders.isEmpty() ? Map.of()
                : orderOptionRepository.findByOrderIdIn(orders.stream().map(Order::getOrderId).toList())
                .stream().collect(Collectors.groupingBy(OrderOption::getOrderId, Collectors.mapping(
                        o -> new OrderQueueResponse.OptionSummary(o.getOptionGroupId(), o.getOptionItemId()),
                        Collectors.toList())));

        List<OrderQueueResponse.OrderSummary> flat = orders.stream().map(o -> {
            Menu menu = menuMap.get(o.getMenuId());
            return new OrderQueueResponse.OrderSummary(o.getOrderId(), o.getDisplayNumber(), menu.menuName,
                    optionMap.getOrDefault(o.getOrderId(), List.of()), o.getStatus().name(),
                    menu.price, menu.price * o.getQuantity(), o.getQuantity());
        }).toList();

        Map<Integer, List<Order>> byTicket = new LinkedHashMap<>();
        for (Order o : orders) byTicket.computeIfAbsent(o.getDisplayNumber(), k -> new ArrayList<>()).add(o);
        List<OrderTicketResponse> tickets = byTicket.values().stream().map(l -> toTicket(l, menuMap)).toList();

        return new OrderQueueResponse(session.sessionId, flat, tickets);
    }

    @Transactional
    public OrderStatusUpdateResponse updateOrderStatus(Long ownerId, Long orderId, OrderStatusUpdateRequest req) {
        if (req == null || req.status == null || req.status.isBlank()) {
            throw new IllegalArgumentException("status는 필수입니다.");
        }
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 주문입니다."));
        checkOwner(ownerId, order);

        Order.Status newStatus;
        try {
            newStatus = Order.Status.valueOf(req.status);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("status 값이 올바르지 않습니다. (ORDERED/COOKING/DONE/CANCEL)");
        }

        Order.Status cur = order.getStatus();
        if (cur == Order.Status.DONE || cur == Order.Status.CANCEL) {
            throw new IllegalArgumentException("이미 종료된 주문은 상태를 변경할 수 없습니다.");
        }
        boolean allowed =
                (cur == Order.Status.ORDERED && newStatus != Order.Status.ORDERED)
                || (cur == Order.Status.COOKING && (newStatus == Order.Status.DONE || newStatus == Order.Status.CANCEL));
        if (!allowed) throw new IllegalArgumentException("허용되지 않는 상태 변경입니다.");

        if (newStatus == Order.Status.CANCEL) {
            // A cancelled order gives its stock back.
            inventoryRepository.findById(order.getMenuId()).ifPresent(inv -> {
                inv.stockQuantity += order.getQuantity();
                inv.isAvailable = true;
                inv.updatedAt = LocalDateTime.now();
                inventoryRepository.save(inv);
            });
        }
        order.updateStatus(newStatus);
        Order saved = orderRepository.save(order);
        return new OrderStatusUpdateResponse(saved.getOrderId(), saved.getStatus());
    }

    private void checkOwner(Long ownerId, Order order) {
        Long truckId = businessSessionRepository.findById(order.getSessionId()).orElseThrow().truckId;
        boolean mine = truckRepository.findByOwnerId(ownerId).map(t -> t.getTruckId().equals(truckId)).orElse(false);
        if (!mine) throw new ForbiddenException("내 트럭의 주문만 바꿀 수 있어요.");
    }

    private Map<Long, Menu> menusOf(List<Order> orders) {
        List<Long> ids = orders.stream().map(Order::getMenuId).distinct().toList();
        return menuRepository.findAllById(ids).stream().collect(Collectors.toMap(m -> m.menuId, m -> m));
    }

    private OrderTicketResponse toTicket(List<Order> lines, Map<Long, Menu> menuMap) {
        Order first = lines.get(0);
        OrderTicketResponse t = new OrderTicketResponse();
        t.orderId = first.getOrderId();
        t.sessionId = first.getSessionId();
        t.displayNumber = first.getDisplayNumber();
        t.createdAt = first.getCreatedAt();
        t.items = lines.stream().map(o -> {
            Menu m = menuMap.get(o.getMenuId());
            return new OrderTicketResponse.Line(o.getOrderId(), o.getMenuId(), m == null ? "삭제된 메뉴" : m.menuName,
                    o.getQuantity(), m == null ? 0 : m.price * o.getQuantity(), o.getStatus());
        }).toList();
        t.totalPrice = t.items.stream().filter(l -> l.status != Order.Status.CANCEL).mapToInt(l -> l.price).sum();
        t.status = ticketStatus(lines);
        return t;
    }

    /** Cooking if any line is cooking; done once nothing waits; cancelled only if every line was. */
    private Order.Status ticketStatus(List<Order> lines) {
        Set<Order.Status> s = lines.stream().map(Order::getStatus).collect(Collectors.toSet());
        if (s.contains(Order.Status.COOKING)) return Order.Status.COOKING;
        if (s.contains(Order.Status.ORDERED)) {
            return s.contains(Order.Status.DONE) ? Order.Status.COOKING : Order.Status.ORDERED;
        }
        if (s.contains(Order.Status.DONE)) return Order.Status.DONE;
        return Order.Status.CANCEL;
    }
}
