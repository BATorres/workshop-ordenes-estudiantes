package com.workshop.ordenes.infrastructure.input.adapter.rest;

import com.workshop.ordenes.domain.OrderStatus;

/** Respuesta de PUT /orders/{id}/pay y /cancel. */
public record OrderStatusResponse(String orderId, OrderStatus status) {}
