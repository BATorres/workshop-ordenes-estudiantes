package com.workshop.ordenes.infrastructure.input.adapter.rest;

import com.workshop.ordenes.domain.OrderEventType;

public record DeadLetterResponse(String eventId, OrderEventType type, String orderId, String errorMessage) {}
