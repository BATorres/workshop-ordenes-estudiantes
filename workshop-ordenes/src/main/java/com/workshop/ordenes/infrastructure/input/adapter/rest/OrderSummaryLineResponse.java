package com.workshop.ordenes.infrastructure.input.adapter.rest;

import java.math.BigDecimal;

public record OrderSummaryLineResponse(String name, int quantity, BigDecimal subtotal) {}
