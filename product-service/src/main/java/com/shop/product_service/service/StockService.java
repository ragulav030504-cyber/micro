package com.shop.product_service.service;

import com.shop.product_service.entity.Product;
import com.shop.product_service.entity.StockReservation;
import com.shop.product_service.event.*;
import com.shop.product_service.repository.StockReservationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class StockService {

    private final MongoTemplate mongoTemplate;
    private final StockReservationRepository reservationRepository;
    private final EventPublisher eventPublisher;

    public void handleOrderCreated(OrderCreatedEvent event) {
        // Idempotency: Kafka can deliver the same message twice.
        if (reservationRepository.existsById(event.orderId())) {
            log.info("Order {} already processed, skipping duplicate event", event.orderId());
            return;
        }

        String failure = tryReserve(event.items());
        String key = String.valueOf(event.orderId());

        if (failure == null) {
            saveReservation(event, "RESERVED");
            eventPublisher.publish(Topics.STOCK_RESERVED, key,
                    new StockReservedEvent(event.orderId(), event.userId(), event.totalAmount()));
            log.info("Stock reserved for order {}", event.orderId());
        } else {
            saveReservation(event, "FAILED");
            eventPublisher.publish(Topics.STOCK_FAILED, key,
                    new StockFailedEvent(event.orderId(), failure));
            log.warn("Stock reservation failed for order {}: {}", event.orderId(), failure);
        }
    }

    /** Returns null on success, or a failure reason. All-or-nothing across the items. */
    private String tryReserve(List<OrderCreatedEvent.Item> items) {
        List<OrderCreatedEvent.Item> reserved = new ArrayList<>();
        for (OrderCreatedEvent.Item item : items) {
            // Atomic: decrement only if enough stock is available. No read-then-write race.
            Query query = new Query(Criteria.where("id").is(item.productId())
                    .and("stock").gte(item.quantity()));
            Update update = new Update()
                    .inc("stock", -item.quantity())
                    .set("updatedAt", LocalDateTime.now());
            Product updated = mongoTemplate.findAndModify(
                    query, update, FindAndModifyOptions.options().returnNew(true), Product.class);

            if (updated == null) {
                release(reserved); // undo the items we already took
                return "Insufficient stock or unknown product: " + item.productId();
            }
            reserved.add(item);
        }
        return null;
    }

    /** Puts stock back. We will also call this from Step 8 when a payment fails. */
    public void release(List<OrderCreatedEvent.Item> items) {
        for (OrderCreatedEvent.Item item : items) {
            Query query = new Query(Criteria.where("id").is(item.productId()));
            Update update = new Update()
                    .inc("stock", item.quantity())
                    .set("updatedAt", LocalDateTime.now());
            mongoTemplate.updateFirst(query, update, Product.class);
        }
    }

    private void saveReservation(OrderCreatedEvent event, String status) {
        reservationRepository.save(StockReservation.builder()
                .orderId(event.orderId())
                .status(status)
                .items(event.items())
                .createdAt(LocalDateTime.now())
                .build());
    }
    /** Called on payment.failed. Releases stock only if the reservation is still RESERVED. */
    public void releaseForOrder(Long orderId) {
        // Atomic status flip RESERVED -> RELEASED. findAndModify returns the OLD document,
        // so a duplicate event finds nothing and releases nothing (idempotent).
        Query query = new Query(Criteria.where("orderId").is(orderId).and("status").is("RESERVED"));
        Update update = new Update().set("status", "RELEASED");
        StockReservation reservation = mongoTemplate.findAndModify(query, update, StockReservation.class);

        if (reservation == null) {
            log.info("No active reservation for order {}, nothing to release", orderId);
            return;
        }
        release(reservation.getItems());
        log.info("Stock released for order {}", orderId);
    }
}