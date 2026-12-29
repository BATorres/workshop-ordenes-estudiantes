package com.workshop.ordenes.infrastructure.input.adapter.rest;

import com.workshop.ordenes.domain.OrderEventType;

/** Body de POST /_debug/events: simula un evento entregado por un broker. */
public record DeliverEventRequest(String eventId, OrderEventType type, String orderId) {}
