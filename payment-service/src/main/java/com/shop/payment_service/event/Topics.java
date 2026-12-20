package com.shop.payment_service.event;

public final class Topics {
    private Topics() {}
    public static final String STOCK_RESERVED = "stock.reserved";
    public static final String PAYMENT_COMPLETED = "payment.completed";
    public static final String PAYMENT_FAILED = "payment.failed";
}