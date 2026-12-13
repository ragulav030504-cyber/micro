package com.shop.order_service.event;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shop.order_service.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class StockEventConsumer {

    private final ObjectMapper objectMapper;
    private final OrderService orderService;

    @KafkaListener(topics = Topics.STOCK_FAILED)
    public void onStockFailed(String message) throws JsonProcessingException {
        log.info("Received stock.failed: {}", message);
        StockFailedEvent event = objectMapper.readValue(message, StockFailedEvent.class);
        orderService.cancelIfPending(event.orderId(), event.reason());
    }
}