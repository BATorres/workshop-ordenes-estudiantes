package com.workshop.ordenes.infrastructure.input.adapter.rest;

import java.util.List;

public record ReconciliationResponse(int missingCount, List<String> missingOrderIds) {}
