package com.workshop.ordenes.infrastructure.exception;

/** Regla de validacion incumplida al ejecutar un Command. Se traduce a HTTP 400. */
public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}
