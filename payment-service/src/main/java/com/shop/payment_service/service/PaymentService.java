package com.shop.payment_service.service;

import com.shop.payment_service.dto.PaymentResponse;
import com.shop.payment_service.entity.Payment;
import com.shop.payment_service.entity.PaymentStatus;
import com.shop.payment_service.event.*;
import com.shop.payment_service.exception.PaymentNotFoundException;
import com.shop.payment_service .repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentProcessor processor;
    private final EventPublisher eventPublisher;

    public void handleStockReserved(StockReservedEvent event) {
        // Idempotency: never charge the same order twice if Kafka redelivers the message.
        if (paymentRepository.existsByOrderId(event.orderId())) {
            log.info("Payment for order {} already processed, skipping duplicate event", event.orderId());
            return;
        }

        PaymentProcessor.Result result = processor.process(event.orderId(), event.totalAmount());
        String key = String.valueOf(event.orderId());

        Payment payment = paymentRepository.save(Payment.builder()
                .orderId(event.orderId())
                .userId(event.userId())
                .amount(event.totalAmount())
                .status(result.success() ? PaymentStatus.SUCCESS : PaymentStatus.FAILED)
                .transactionRef(result.transactionRef())
                .failureReason(result.failureReason())
                .build());

        if (result.success()) {
            eventPublisher.publish(Topics.PAYMENT_COMPLETED, key,
                    new PaymentCompletedEvent(event.orderId(), payment.getId(), payment.getTransactionRef()));
            log.info("Payment succeeded for order {}", event.orderId());
        } else {
            eventPublisher.publish(Topics.PAYMENT_FAILED, key,
                    new PaymentFailedEvent(event.orderId(), result.failureReason()));
            log.warn("Payment failed for order {}: {}", event.orderId(), result.failureReason());
        }
    }

    public PaymentResponse getByOrder(Long userId, Long orderId) {
        return paymentRepository.findByOrderIdAndUserId(orderId, userId)
                .map(p -> new PaymentResponse(p.getId(), p.getOrderId(), p.getAmount(),
                        p.getStatus().name(), p.getTransactionRef(), p.getFailureReason(), p.getCreatedAt()))
                .orElseThrow(() -> new PaymentNotFoundException(orderId));
    }
}