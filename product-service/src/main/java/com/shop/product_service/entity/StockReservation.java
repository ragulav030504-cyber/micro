package com.shop.product_service.entity;

import com.shop.product_service.event.OrderCreatedEvent;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "stock_reservations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockReservation {

    @Id
    private Long orderId;                       // one reservation per order

    private String status;                      // RESERVED, FAILED, RELEASED
    private List<OrderCreatedEvent.Item> items;
    private LocalDateTime createdAt;
}