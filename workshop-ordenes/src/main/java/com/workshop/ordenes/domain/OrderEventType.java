package com.workshop.ordenes.domain;

/** Tipos de evento que los Commands publican en la outbox. */
public enum OrderEventType {
    ORDER_CREATED,
    ORDER_PAID,
    ORDER_CANCELLED
}
