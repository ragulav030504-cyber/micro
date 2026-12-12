package com.shop.order_service.controller;

import com.shop.order_service.dto.CreateOrderRequest;
import com.shop.order_service.dto.OrderResponse;
import com.shop.order_service.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // X-User-Id will be set by the API gateway after JWT validation (Step 9).
    // For now we pass it manually in Postman.
    @PostMapping
    public ResponseEntity<OrderResponse> create(@RequestHeader("X-User-Id") Long userId,
                                                @Valid @RequestBody CreateOrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.createOrder(userId, request));
    }

    @GetMapping
    public List<OrderResponse> myOrders(@RequestHeader("X-User-Id") Long userId) {
        return orderService.getMyOrders(userId);
    }

    @GetMapping("/{id}")
    public OrderResponse myOrder(@RequestHeader("X-User-Id") Long userId, @PathVariable Long id) {
        return orderService.getMyOrder(userId, id);
    }
}