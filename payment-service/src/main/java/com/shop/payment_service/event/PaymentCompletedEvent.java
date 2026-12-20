package com.shop.payment_service.event;

public record PaymentCompletedEvent(Long orderId, Long paymentId, String transactionRef) {}