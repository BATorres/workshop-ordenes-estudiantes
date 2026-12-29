package com.workshop.ordenes.infrastructure.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Punto unico donde las excepciones de negocio se traducen a respuestas HTTP.
 * Los servicios lanzan excepciones especificas; nunca conocen codigos HTTP.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidation(ValidationException exception) {
        return buildResponse(HttpStatus.BAD_REQUEST, exception);
    }

    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleOrderNotFound(OrderNotFoundException exception) {
        return buildResponse(HttpStatus.NOT_FOUND, exception);
    }

    @ExceptionHandler(InvalidStateTransitionException.class)
    public ResponseEntity<ErrorResponse> handleInvalidStateTransition(InvalidStateTransitionException exception) {
        return buildResponse(HttpStatus.CONFLICT, exception);
    }

    private ResponseEntity<ErrorResponse> buildResponse(HttpStatus status, RuntimeException exception) {
        return ResponseEntity.status(status).body(new ErrorResponse(exception.getMessage()));
    }
}
