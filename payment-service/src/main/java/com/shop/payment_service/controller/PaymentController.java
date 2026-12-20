package com.shop.payment_service.controller;

import com.shop.payment_service.dto.PaymentResponse;
import com.shop.payment_service.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    // X-User-Id will come from the gateway in Step 9.
    @GetMapping("/order/{orderId}")
    public PaymentResponse getByOrder(@RequestHeader("X-User-Id") Long userId,
                                      @PathVariable Long orderId) {
        return paymentService.getByOrder(userId, orderId);
    }
}