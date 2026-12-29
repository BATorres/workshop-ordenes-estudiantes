package com.workshop.ordenes;

import com.workshop.ordenes.domain.Order;
import com.workshop.ordenes.domain.OrderEvent;
import com.workshop.ordenes.domain.OrderEventType;
import com.workshop.ordenes.domain.OrderItem;
import com.workshop.ordenes.domain.OrderStatus;
import com.workshop.ordenes.infrastructure.exception.InvalidStateTransitionException;
import com.workshop.ordenes.infrastructure.exception.OrderNotFoundException;
import com.workshop.ordenes.infrastructure.exception.ValidationException;
import com.workshop.ordenes.support.Wiring;
import org.junit.jupiter.api.Test;
import reactor.test.StepVerifier;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Paso 2: OrderCommandServiceImpl. */
class Paso2CommandsTest {

    private final Wiring w = new Wiring();

    @Test
    void createOrder_guardaLaOrdenPendienteYPublicaEventoEnOutbox() {
        String orderId = w.createDefaultOrder();

        Order saved = w.orderAdapter.findOrderById(orderId).block();
        assertEquals(OrderStatus.PENDING, saved.getStatus());
        assertEquals("c1", saved.getCustomerId());

        List<OrderEvent> events = w.pollPendingEvents();
        assertEquals(1, events.size());
        assertEquals(OrderEventType.ORDER_CREATED, events.get(0).getType());
        assertEquals(orderId, events.get(0).getOrderId());
    }

    @Test
    void createOrder_conClienteInexistente_terminaConValidationException() {
        StepVerifier.create(w.commands.createOrder("no-existe", List.of(OrderItem.of("p1", 1))))
                .expectErrorSatisfies(error -> {
                    assertTrue(error instanceof ValidationException);
                    assertEquals("Customer not found", error.getMessage());
                })
                .verify();
        assertTrue(w.pollPendingEvents().isEmpty(), "una orden invalida no debe publicar eventos");
    }

    @Test
    void createOrder_sinItemsOConProductoInexistente_terminaConValidationException() {
        StepVerifier.create(w.commands.createOrder("c1", List.of()))
                .expectError(ValidationException.class)
                .verify();
        StepVerifier.create(w.commands.createOrder("c1", List.of(OrderItem.of("zzz", 1))))
                .expectError(ValidationException.class)
                .verify();
    }

    @Test
    void payOrder_cambiaAPaidYPublicaEvento() {
        String orderId = w.createDefaultOrder();
        w.pollPendingEvents();

        StepVerifier.create(w.commands.payOrder(orderId)).verifyComplete();

        assertEquals(OrderStatus.PAID, w.orderAdapter.findOrderById(orderId).block().getStatus());
        assertEquals(OrderEventType.ORDER_PAID, w.pollPendingEvents().get(0).getType());
    }

    @Test
    void payOrder_dosVeces_terminaConInvalidStateTransition() {
        String orderId = w.createDefaultOrder();
        w.commands.payOrder(orderId).block();

        StepVerifier.create(w.commands.payOrder(orderId))
                .expectError(InvalidStateTransitionException.class)
                .verify();
    }

    @Test
    void payOrder_inexistente_terminaConOrderNotFound() {
        StepVerifier.create(w.commands.payOrder("nope"))
                .expectError(OrderNotFoundException.class)
                .verify();
    }

    @Test
    void cancelOrder_pendiente_cambiaACancelledYPublicaEvento() {
        String orderId = w.createDefaultOrder();
        w.pollPendingEvents();

        StepVerifier.create(w.commands.cancelOrder(orderId)).verifyComplete();

        assertEquals(OrderStatus.CANCELLED, w.orderAdapter.findOrderById(orderId).block().getStatus());
        assertEquals(OrderEventType.ORDER_CANCELLED, w.pollPendingEvents().get(0).getType());
    }

    @Test
    void cancelOrder_yaPagada_terminaConInvalidStateTransition() {
        String orderId = w.createDefaultOrder();
        w.commands.payOrder(orderId).block();

        StepVerifier.create(w.commands.cancelOrder(orderId))
                .expectError(InvalidStateTransitionException.class)
                .verify();
    }
}
