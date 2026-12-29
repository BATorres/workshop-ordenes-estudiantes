package com.workshop.ordenes;

import com.workshop.ordenes.domain.Order;
import com.workshop.ordenes.domain.OrderItem;
import com.workshop.ordenes.domain.OrderStatus;
import com.workshop.ordenes.domain.OrderSummary;
import com.workshop.ordenes.support.Wiring;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Paso 4: OrderSummaryAssembler (el Read Model desnormalizado). */
class Paso4SummaryAssemblerTest {

    private final Wiring w = new Wiring();

    private Order orderWith(String id, List<OrderItem> items) {
        return Order.builder().id(id).customerId("c1").items(items).status(OrderStatus.PENDING).build();
    }

    @Test
    void assemble_desnormalizaNombreTotalEItems() {
        Order order = orderWith("o1", List.of(OrderItem.of("p1", 2), OrderItem.of("p2", 1)));

        OrderSummary summary = w.assembler.assemble(order).block();

        assertEquals("o1", summary.getOrderId());
        assertEquals("c1", summary.getCustomerId());
        assertEquals("Ana Torres", summary.getCustomerName());
        assertEquals(0, new BigDecimal("75").compareTo(summary.getTotal()), "2 x 15 + 1 x 45 = 75");
        assertEquals(OrderStatus.PENDING, summary.getStatus());
        assertEquals(2, summary.getItems().size());
        assertEquals("Mouse", summary.getItems().get(0).getName());
        assertEquals(0, new BigDecimal("30").compareTo(summary.getItems().get(0).getSubtotal()));
        assertEquals("Teclado", summary.getItems().get(1).getName());
    }

    @Test
    void assemble_conProductoDesconocido_usaElIdComoNombreYSumaCero() {
        Order order = orderWith("o2", List.of(OrderItem.of("p1", 1), OrderItem.of("zzz", 5)));

        OrderSummary summary = w.assembler.assemble(order).block();

        assertEquals(0, new BigDecimal("15").compareTo(summary.getTotal()));
        assertEquals("zzz", summary.getItems().get(1).getName());
    }
}
