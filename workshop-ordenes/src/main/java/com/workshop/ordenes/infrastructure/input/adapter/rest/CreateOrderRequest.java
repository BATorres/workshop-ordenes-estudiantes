package com.workshop.ordenes.infrastructure.input.adapter.rest;

import java.util.List;

/** Body del POST /orders. */
public record CreateOrderRequest(String customerId, List<OrderItemRequest> items) {}
