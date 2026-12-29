package com.workshop.ordenes.infrastructure.exception;

/** La orden referenciada no existe en el Write Model. Se traduce a HTTP 404. */
public class OrderNotFoundException extends RuntimeException {
    public OrderNotFoundException(String orderId) {
        super("Order not found: " + orderId);
    }
}
