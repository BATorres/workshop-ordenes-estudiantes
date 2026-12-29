package com.workshop.ordenes.infrastructure.input.adapter.rest;

import java.math.BigDecimal;

public record CustomerStatsResponse(String customerId, int orderCount, BigDecimal totalAmount) {}
