package com.shop.payment_service.event;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shop.payment_service.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class StockEventConsumer {

    private final ObjectMapper objectMapper;
    private final PaymentService paymentService;

    @KafkaListener(topics = Topics.STOCK_RESERVED)
    public void onStockReserved(String message) throws JsonProcessingException {
        log.info("Received stock.reserved: {}", message);
        StockReservedEvent event = objectMapper.readValue(message, StockReservedEvent.class);
        paymentService.handleStockReserved(event);
    }
}