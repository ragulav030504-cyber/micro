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
public class PaymentEventConsumer {

    private final ObjectMapper objectMapper;
    private final OrderService orderService;

    @KafkaListener(topics = Topics.PAYMENT_COMPLETED)
    public void onPaymentCompleted(String message) throws JsonProcessingException {
        log.info("Received payment.completed: {}", message);
        PaymentCompletedEvent event = objectMapper.readValue(message, PaymentCompletedEvent.class);
        orderService.confirmIfPending(event.orderId());
    }

    @KafkaListener(topics = Topics.PAYMENT_FAILED)
    public void onPaymentFailed(String message) throws JsonProcessingException {
        log.info("Received payment.failed: {}", message);
        PaymentFailedEvent event = objectMapper.readValue(message, PaymentFailedEvent.class);
        orderService.cancelIfPending(event.orderId(), "Payment failed: " + event.reason());
    }
}