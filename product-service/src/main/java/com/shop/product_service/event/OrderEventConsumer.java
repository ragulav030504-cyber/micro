package com.shop.product_service.event;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shop.product_service.service.StockService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventConsumer {

    private final ObjectMapper objectMapper;
    private final StockService stockService;

    @KafkaListener(topics = Topics.ORDER_CREATED)
    public void onOrderCreated(String message) throws JsonProcessingException {
        log.info("Received order.created: {}", message);
        OrderCreatedEvent event = objectMapper.readValue(message, OrderCreatedEvent.class);
        stockService.handleOrderCreated(event);
    }
}