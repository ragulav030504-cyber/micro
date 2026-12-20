package com.shop.order_service.event;

public record PaymentCompletedEvent(Long orderId, Long paymentId, String transactionRef) {}