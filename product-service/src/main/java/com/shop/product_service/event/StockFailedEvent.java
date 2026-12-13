package com.shop.product_service.event;

public record StockFailedEvent(Long orderId, String reason) {}