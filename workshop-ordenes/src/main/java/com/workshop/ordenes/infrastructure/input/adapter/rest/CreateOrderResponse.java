package com.workshop.ordenes.infrastructure.input.adapter.rest;

/** Respuesta 201 del POST /orders: un command devuelve solo el id de lo creado. */
public record CreateOrderResponse(String orderId) {}
