package com.shop.product_service.event;

public final class Topics {
    private Topics() {}
    public static final String ORDER_CREATED = "order.created";
    public static final String STOCK_RESERVED = "stock.reserved";
    public static final String STOCK_FAILED = "stock.failed";
    public static final String PAYMENT_FAILED = "payment.failed";
}