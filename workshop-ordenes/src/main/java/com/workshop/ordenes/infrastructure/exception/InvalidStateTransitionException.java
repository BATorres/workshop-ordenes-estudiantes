package com.workshop.ordenes.infrastructure.exception;

/** Transicion de estado no permitida (por ejemplo pagar una orden ya pagada). Se traduce a HTTP 409. */
public class InvalidStateTransitionException extends RuntimeException {
    public InvalidStateTransitionException(String message) {
        super(message);
    }
}
