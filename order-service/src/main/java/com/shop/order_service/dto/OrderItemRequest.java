package com.shop.order_service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record OrderItemRequest(
        @NotBlank(message = "productId is required") String productId,
        @Min(value = 1, message = "Quantity must be at least 1") int quantity
) {}