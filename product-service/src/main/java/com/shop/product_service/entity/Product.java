package com.shop.product_service.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Document(collection = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    private String id;

    @Indexed
    private String name;

    private String description;

    private BigDecimal price;

    @Indexed
    private String category;

    private int stock;

    // Flexible per-product fields, e.g. {"color":"black","ram":"16GB"}
    private Map<String, String> attributes;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}