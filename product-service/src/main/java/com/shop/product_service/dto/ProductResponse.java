package com.shop.product_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

public record ProductResponse(
        String id, String name, String description, BigDecimal price,
        String category, int stock, Map<String, String> attributes,
        LocalDateTime createdAt, LocalDateTime updatedAt
) {}