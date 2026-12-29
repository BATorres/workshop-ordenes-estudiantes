package com.workshop.ordenes;

import com.workshop.ordenes.domain.CustomerStats;
import com.workshop.ordenes.domain.OrderEvent;
import com.workshop.ordenes.support.Wiring;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Paso 7: el mismo evento entregado dos veces no debe corromper el Read Model. */
class Paso7IdempotenceTest {

    private final Wiring w = new Wiring();

    @Test
    void eventoDuplicado_seAplicaUnaSolaVez() {
        w.createDefaultOrder();
        OrderEvent event = w.pollPendingEvents().get(0);

        w.projection.projectEvent(event).block();
        w.projection.projectEvent(event).block(); // el broker reentrega el mismo mensaje

        CustomerStats stats = w.queries.getCustomerStats("c1").block();
        assertEquals(1, stats.getOrderCount(), "sin idempotencia esto seria 2");
        assertEquals(0, new BigDecimal("30").compareTo(stats.getTotalAmount()), "sin idempotencia esto seria 60");
        assertTrue(w.outboxAdapter.isEventProcessed(event.getEventId()).block());
    }

    @Test
    void eventosDistintos_siSeAplicanTodos() {
        w.createDefaultOrder();
        w.createDefaultOrder();
        w.projection.projectPendingEvents().block();

        assertEquals(2, w.queries.getCustomerStats("c1").block().getOrderCount());
    }
}
