package com.shop.order_service.exception;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String name, int available, int requested) {
        super("Insufficient stock for '" + name + "': available " + available + ", requested " + requested);
    }
}