package com.shop.order_service.dto;

import java.math.BigDecimal;

public record ProductDto(String id, String name, BigDecimal price, int stock) {}