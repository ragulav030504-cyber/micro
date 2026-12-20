package com.shop.product_service.event;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shop.product_service.service.StockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentEventConsumer {

    private final ObjectMapper objectMapper;
    private final StockService stockService;

    @KafkaListener(topics = Topics.PAYMENT_FAILED)
    public void onPaymentFailed(String message) throws JsonProcessingException {
        log.info("Received payment.failed: {}", message);
        PaymentFailedEvent event = objectMapper.readValue(message, PaymentFailedEvent.class);
        stockService.releaseForOrder(event.orderId());
    }
}