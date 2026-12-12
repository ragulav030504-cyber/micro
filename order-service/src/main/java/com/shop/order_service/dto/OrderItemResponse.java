package com.shop.order_service.dto;

import java.math.BigDecimal;

public record OrderItemResponse(
        String productId, String productName, BigDecimal unitPrice, int quantity, BigDecimal lineTotal
) {}