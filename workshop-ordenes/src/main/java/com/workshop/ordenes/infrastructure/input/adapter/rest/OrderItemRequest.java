package com.workshop.ordenes.infrastructure.input.adapter.rest;

/** Item de una orden en el body del POST /orders. */
public record OrderItemRequest(String productId, int quantity) {}
