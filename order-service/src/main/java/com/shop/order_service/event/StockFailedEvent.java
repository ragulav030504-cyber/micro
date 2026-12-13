package com.shop.order_service.event;

public record StockFailedEvent(Long orderId, String reason) {}