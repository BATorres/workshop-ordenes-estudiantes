package com.workshop.ordenes.infrastructure.input.adapter.rest;

import com.workshop.ordenes.domain.OrderStatus;

import java.time.Instant;
import java.util.List;

/** Orden completa del Write Model (GET /orders/{id}). */
public record OrderResponse(String id, String customerId, List<OrderItemResponse> items,
                            OrderStatus status, Instant createdAt) {}
