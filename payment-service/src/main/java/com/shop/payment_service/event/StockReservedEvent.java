package com.shop.payment_service.event;

import java.math.BigDecimal;

public record StockReservedEvent(Long orderId, Long userId, BigDecimal totalAmount) {}