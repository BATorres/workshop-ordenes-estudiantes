package com.workshop.ordenes.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

/**
 * WRITE MODEL. Es la fuente de verdad: normalizado (solo ids) y con las reglas de negocio.
 * Lo escriben unicamente los Commands. Las Queries de resumen NO lo leen: usan el Read Model (OrderSummary).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    private String id;
    private String customerId;
    private List<OrderItem> items;
    private OrderStatus status;
    private Instant createdAt;

    /** Regla de negocio: solo una orden PENDING puede pagarse o cancelarse. */
    public boolean isPending() {
        return status == OrderStatus.PENDING;
    }
}
