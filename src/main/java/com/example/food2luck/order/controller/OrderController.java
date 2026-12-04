package com.example.food2luck.order.controller;

import com.example.food2luck.common.web.CurrentUser;
import com.example.food2luck.order.dto.*;
import com.example.food2luck.order.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /** One menu. Guests can order too (QR). */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderCreateResponse createOrder(@RequestBody OrderCreateRequest req, Authentication authentication) {
        return orderService.createOrder(req, CurrentUser.idOrNull(authentication));
    }

    /** Everything in the cart under one ticket number. */
    @PostMapping("/cart")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderTicketResponse createCartOrder(@RequestBody CartOrderRequest req, Authentication authentication) {
        return orderService.createCartOrder(req, CurrentUser.idOrNull(authentication));
    }

    @GetMapping("/{orderId}")
    public OrderTicketResponse getOrderTicket(@PathVariable("orderId") Long orderId) {
        return orderService.getOrderTicket(orderId);
    }

    /** The owner's waiting orders. */
    @GetMapping
    public OrderQueueResponse getOrderQueue(
            @RequestParam(value = "session_id", required = false) Long sessionId,
            Authentication authentication
    ) {
        return orderService.getOrderQueue(CurrentUser.id(authentication), sessionId);
    }

    @PatchMapping("/{orderId}")
    public OrderStatusUpdateResponse updateOrderStatus(
            @PathVariable("orderId") Long orderId,
            @RequestBody OrderStatusUpdateRequest req,
            Authentication authentication
    ) {
        return orderService.updateOrderStatus(CurrentUser.id(authentication), orderId, req);
    }

    @GetMapping("/{orderId}/eta")
    public Map<String, Object> getEta(@PathVariable("orderId") Long orderId) {
        return orderService.getOrderEta(orderId);
    }
}
