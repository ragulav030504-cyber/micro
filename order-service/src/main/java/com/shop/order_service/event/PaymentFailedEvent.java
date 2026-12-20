package com.shop.order_service.event;

public record PaymentFailedEvent(Long orderId, String reason) {}