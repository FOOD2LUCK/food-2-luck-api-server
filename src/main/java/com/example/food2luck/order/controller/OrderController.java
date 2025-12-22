package com.example.food2luck.order.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.example.food2luck.order.dto.OrderCreateRequest;
import com.example.food2luck.order.dto.OrderCreateResponse;
import com.example.food2luck.order.dto.OrderEtaResponse;
import com.example.food2luck.order.dto.OrderQueueResponse;
import com.example.food2luck.order.service.OrderService;
import com.example.food2luck.order.dto.OrderTicketResponse;
import com.example.food2luck.order.dto.OrderStatusUpdateRequest;
import com.example.food2luck.order.dto.OrderStatusUpdateResponse;
import org.springframework.security.core.Authentication;


@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderCreateResponse createOrder(
            @RequestBody OrderCreateRequest req,
            Authentication authentication
    ) {
        Long userId = authentication != null
                ? Long.parseLong(authentication.getPrincipal().toString())
                : null;

        return orderService.createOrder(req, userId);
    }


    @GetMapping("/{orderId}")
    public OrderTicketResponse getOrderTicket( 
            @PathVariable("orderId") Long orderId
    ) {
        return orderService.getOrderTicket(orderId);
    }

    @GetMapping
    public OrderQueueResponse getOrderQueue(
            @RequestParam("session_id") Long sessionId
    ) {
        return orderService.getOrderQueue(sessionId);
    }
  
    @PatchMapping("/{orderId}")
    public OrderStatusUpdateResponse updateOrderStatus(
            @PathVariable("orderId") Long orderId,
            @RequestBody OrderStatusUpdateRequest req
    ) {
        return orderService.updateOrderStatus(orderId, req);
    }

    @GetMapping("/{orderId}/eta")
    public OrderEtaResponse getEta(@PathVariable("orderId") Long orderId) {
        return orderService.getOrderEta(orderId);
    }
}
