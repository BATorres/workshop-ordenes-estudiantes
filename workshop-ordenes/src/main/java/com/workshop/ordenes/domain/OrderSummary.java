package com.workshop.ordenes.domain;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.util.List;

/**
 * READ MODEL desnormalizado: contiene todo lo necesario para mostrar una orden (nombre del cliente,
 * nombres de productos, total). Lo escribe unicamente el projector; lo leen las Queries.
 * Es inmutable: para cambiar el estado se crea una copia con withStatus().
 */
@Value
@Builder(toBuilder = true)
public class OrderSummary {
    String orderId;
    String customerId;
    String customerName;
    BigDecimal total;
    OrderStatus status;
    List<OrderSummaryLine> items;

    public OrderSummary withStatus(OrderStatus newStatus) {
        return toBuilder().status(newStatus).build();
    }
}
