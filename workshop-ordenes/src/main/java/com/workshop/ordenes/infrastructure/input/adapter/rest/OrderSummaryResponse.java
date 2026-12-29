package com.workshop.ordenes.infrastructure.input.adapter.rest;

import com.workshop.ordenes.domain.OrderStatus;

import java.math.BigDecimal;
import java.util.List;

/** Resumen desnormalizado del Read Model (GET /orders/{id}/summary). */
public record OrderSummaryResponse(String orderId, String customerId, String customerName, BigDecimal total,
                                   OrderStatus status, List<OrderSummaryLineResponse> items) {}
