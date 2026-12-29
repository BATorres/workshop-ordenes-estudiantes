package com.workshop.ordenes;

import com.workshop.ordenes.domain.CustomerStats;
import com.workshop.ordenes.domain.OrderStatus;
import com.workshop.ordenes.domain.OrderSummary;
import com.workshop.ordenes.support.Wiring;
import org.junit.jupiter.api.Test;
import reactor.test.StepVerifier;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Paso 5: OrderProjectionServiceImpl (todavia SIN idempotencia). */
class Paso5ProjectionTest {

    private final Wiring w = new Wiring();

    @Test
    void ordenCreada_apareceEnElReadModelDespuesDeProyectar() {
        String orderId = w.createDefaultOrder();
        StepVerifier.create(w.queries.getOrderSummaryById(orderId)).verifyComplete(); // antes: no existe

        w.projection.projectPendingEvents().block();

        OrderSummary summary = w.queries.getOrderSummaryById(orderId).block();
        assertEquals("Ana Torres", summary.getCustomerName());
        assertEquals(0, new BigDecimal("30").compareTo(summary.getTotal()));
        assertEquals(OrderStatus.PENDING, summary.getStatus());
    }

    @Test
    void pagoYCancelacion_sePropaganAlReadModel() {
        String paidId = w.createDefaultOrder();
        String cancelledId = w.createDefaultOrder();
        w.projection.projectPendingEvents().block();

        w.commands.payOrder(paidId).block();
        w.commands.cancelOrder(cancelledId).block();
        w.projection.projectPendingEvents().block();

        assertEquals(OrderStatus.PAID, w.queries.getOrderSummaryById(paidId).block().getStatus());
        assertEquals(OrderStatus.CANCELLED, w.queries.getOrderSummaryById(cancelledId).block().getStatus());
    }

    @Test
    void customerOrders_devuelveLasOrdenesProyectadasDelCliente() {
        w.createDefaultOrder();
        w.createDefaultOrder();
        w.projection.projectPendingEvents().block();

        StepVerifier.create(w.queries.getOrderSummariesByCustomer("c1")).expectNextCount(2).verifyComplete();
    }

    @Test
    void customerStats_acumulaCantidadYMontoYDescuentaAlCancelar() {
        String firstOrderId = w.createDefaultOrder();
        w.createDefaultOrder();
        w.projection.projectPendingEvents().block();

        CustomerStats stats = w.queries.getCustomerStats("c1").block();
        assertEquals(2, stats.getOrderCount());
        assertEquals(0, new BigDecimal("60").compareTo(stats.getTotalAmount()));

        w.commands.cancelOrder(firstOrderId).block();
        w.projection.projectPendingEvents().block();

        stats = w.queries.getCustomerStats("c1").block();
        assertEquals(1, stats.getOrderCount());
        assertEquals(0, new BigDecimal("30").compareTo(stats.getTotalAmount()));
    }
}
