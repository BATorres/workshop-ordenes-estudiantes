package com.workshop.ordenes.domain;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;

/** Linea del Read Model: ya trae el nombre del producto y el subtotal calculado (cero joins al leer). */
@Value
@Builder
public class OrderSummaryLine {
    String name;
    int quantity;
    BigDecimal subtotal;
}
