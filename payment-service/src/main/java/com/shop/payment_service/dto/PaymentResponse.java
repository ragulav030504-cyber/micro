package com.shop.payment_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
        Long id, Long orderId, BigDecimal amount, String status,
        String transactionRef, String failureReason, LocalDateTime createdAt
) {}