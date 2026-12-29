package com.workshop.ordenes.domain;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;

/**
 * Segundo READ MODEL: acumulados por cliente.
 * A diferencia de OrderSummary (que se pisa con un upsert), este se INCREMENTA en cada evento.
 * Por eso un evento duplicado lo corrompe si el projector no es idempotente (Paso 7).
 */
@Value
@Builder(toBuilder = true)
public class CustomerStats {
    String customerId;
    int orderCount;
    BigDecimal totalAmount;

    public static CustomerStats empty(String customerId) {
        return CustomerStats.builder().customerId(customerId).orderCount(0).totalAmount(BigDecimal.ZERO).build();
    }

    public CustomerStats withOrderAdded(BigDecimal orderTotal) {
        return toBuilder().orderCount(orderCount + 1).totalAmount(totalAmount.add(orderTotal)).build();
    }

    public CustomerStats withOrderRemoved(BigDecimal orderTotal) {
        return toBuilder().orderCount(orderCount - 1).totalAmount(totalAmount.subtract(orderTotal)).build();
    }
}
