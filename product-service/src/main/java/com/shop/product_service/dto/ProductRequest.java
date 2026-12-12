package com.shop.product_service.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.Map;

public record ProductRequest(
        @NotBlank(message = "Name is required") String name,
        String description,
        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.01", message = "Price must be greater than 0") BigDecimal price,
        @NotBlank(message = "Category is required") String category,
        @Min(value = 0, message = "Stock cannot be negative") int stock,
        Map<String, String> attributes
) {}