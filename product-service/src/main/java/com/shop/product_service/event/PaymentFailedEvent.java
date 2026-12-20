package com.shop.product_service.event;

public record PaymentFailedEvent(Long orderId, String reason) {}