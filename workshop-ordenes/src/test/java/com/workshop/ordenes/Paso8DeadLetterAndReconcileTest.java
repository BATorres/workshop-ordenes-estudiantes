package com.workshop.ordenes;

import com.workshop.ordenes.domain.DeadLetter;
import com.workshop.ordenes.domain.OrderEvent;
import com.workshop.ordenes.domain.OrderEventType;
import com.workshop.ordenes.domain.ReconciliationReport;
import com.workshop.ordenes.support.Wiring;
import org.junit.jupiter.api.Test;
import reactor.test.StepVerifier;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Paso 8: Dead Letter Queue y reconciliacion. */
class Paso8DeadLetterAndReconcileTest {

    private final Wiring w = new Wiring();

    @Test
    void eventoQueFalla_vaALaDeadLetterQueueEnVezDePerderseEnSilencio() {
        OrderEvent badEvent = OrderEvent.builder()
                .eventId("evento-malo-1").type(OrderEventType.ORDER_CREATED).orderId("orden-que-no-existe").build();

        // projectEvent nunca debe terminar en error: el fallo se absorbe y se manda a la DLQ
        StepVerifier.create(w.projection.projectEvent(badEvent)).verifyComplete();

        List<DeadLetter> deadLetters = w.projection.findDeadLetters().collectList().block();
        assertEquals(1, deadLetters.size());
        assertEquals(badEvent, deadLetters.get(0).getEvent());
        assertNotNull(deadLetters.get(0).getErrorMessage());
        assertFalse(deadLetters.get(0).getErrorMessage().isBlank());
    }

    @Test
    void reconcile_detectaOrdenesQueNuncaLlegaronAlReadModel() {
        String firstId = w.createDefaultOrder();
        String secondId = w.createDefaultOrder();
        // projector "apagado": nadie procesa la outbox

        ReconciliationReport report = w.projection.findOrdersMissingFromReadModel().block();

        assertEquals(2, report.getMissingCount());
        assertTrue(report.getMissingOrderIds().containsAll(List.of(firstId, secondId)));
    }

    @Test
    void reconcile_sinDiferencias_devuelveCero() {
        w.createDefaultOrder();
        w.projection.projectPendingEvents().block();

        assertEquals(0, w.projection.findOrdersMissingFromReadModel().block().getMissingCount());
    }
}
