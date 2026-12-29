package com.workshop.ordenes;

import com.workshop.ordenes.domain.OrderStatus;
import com.workshop.ordenes.domain.OrderSummary;
import com.workshop.ordenes.domain.OrderSummaryLine;
import com.workshop.ordenes.support.Wiring;
import org.junit.jupiter.api.Test;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.util.List;

/** Paso 3: OrderQueryServiceImpl. Command y Query separados ANTES de que el Read Model tenga datos. */
class Paso3QueriesTest {

    private final Wiring w = new Wiring();

    @Test
    void getOrderById_leeDelWriteModel() {
        String orderId = w.createDefaultOrder();

        StepVerifier.create(w.queries.getOrderById(orderId)).expectNextCount(1).verifyComplete();
        StepVerifier.create(w.queries.getOrderById("nope")).verifyComplete(); // vacio = no encontrado
    }

    @Test
    void getOrderSummaryById_esVacioMientrasNadieProyecte() {
        String orderId = w.createDefaultOrder();

        // Esperado, no es un bug: el Read Model todavia no se sincronizo.
        StepVerifier.create(w.queries.getOrderSummaryById(orderId)).verifyComplete();
    }

    @Test
    void queriesDelReadModel_leenDelReadModel_noDelWriteModel() {
        OrderSummary summary = OrderSummary.builder()
                .orderId("o1").customerId("c1").customerName("Ana Torres")
                .total(new BigDecimal("30")).status(OrderStatus.PENDING)
                .items(List.of(OrderSummaryLine.builder().name("Mouse").quantity(2).subtotal(new BigDecimal("30")).build()))
                .build();
        w.summaryAdapter.saveSummary(summary).block();

        StepVerifier.create(w.queries.getOrderSummaryById("o1")).expectNext(summary).verifyComplete();
        StepVerifier.create(w.queries.getOrderSummariesByCustomer("c1")).expectNext(summary).verifyComplete();
        StepVerifier.create(w.queries.getOrderSummariesByCustomer("otro")).verifyComplete();
    }
}
