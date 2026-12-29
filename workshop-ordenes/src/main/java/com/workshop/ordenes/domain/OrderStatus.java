package com.workshop.ordenes.domain;

/** Estados posibles de una orden. Transiciones validas: PENDING -> PAID  y  PENDING -> CANCELLED. */
public enum OrderStatus {
    PENDING,
    PAID,
    CANCELLED
}
