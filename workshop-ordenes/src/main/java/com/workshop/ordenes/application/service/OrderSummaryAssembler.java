package com.workshop.ordenes.application.service;

import com.workshop.ordenes.application.output.port.CatalogOutputPort;
import com.workshop.ordenes.domain.Order;
import com.workshop.ordenes.domain.OrderItem;
import com.workshop.ordenes.domain.OrderSummary;
import com.workshop.ordenes.domain.OrderSummaryLine;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * ===================== PASO 4 - READ MODEL DESNORMALIZADO =====================
 * Test que valida este paso:  Paso4SummaryAssemblerTest
 *
 * Convierte una Order (Write Model: solo ids) en un OrderSummary (Read Model: listo para mostrar).
 * Se resuelven nombres y se calcula el total UNA SOLA VEZ, al proyectar, para que las queries
 * nunca tengan que hacer joins.
 *
 *   customerName -> nombre del cliente en el catalogo (si no existe, usar el customerId)
 *   items        -> una OrderSummaryLine por item: nombre del producto, quantity y subtotal (precio x quantity)
 *                   (si el producto no existe: usar el productId como nombre y subtotal cero)
 *   total        -> suma de los subtotales. Usen BigDecimal, nunca double.
 *   status       -> el de la orden
 */
@Component
@RequiredArgsConstructor
public class OrderSummaryAssembler {

    private final CatalogOutputPort catalogOutputPort;

    public Mono<OrderSummary> assemble(Order order) {
        // TODO Paso 4: combinar con Mono.zip(resolveCustomerName(...), <lineas>) y luego .map(buildSummary(...)).
        // Pista para las lineas: Flux.fromIterable(order.getItems()).concatMap(this::buildSummaryLine).collectList()
        throw new UnsupportedOperationException("TODO Paso 4: assemble");
    }

    /** TODO Paso 4: catalogOutputPort.findCustomerById(...).map(Customer::getName).defaultIfEmpty(customerId). */
    private Mono<String> resolveCustomerName(String customerId) {
        throw new UnsupportedOperationException("TODO Paso 4: resolveCustomerName");
    }

    /**
     * TODO Paso 4: catalogOutputPort.findProductById(...) -> map a OrderSummaryLine con el nombre real y
     * subtotal = price.multiply(BigDecimal.valueOf(quantity)); defaultIfEmpty(linea con productId y subtotal cero).
     */
    private Mono<OrderSummaryLine> buildSummaryLine(OrderItem item) {
        throw new UnsupportedOperationException("TODO Paso 4: buildSummaryLine");
    }

    /** TODO Paso 4: sumar los subtotales (reduce con BigDecimal.ZERO) y armar el OrderSummary con su builder. */
    private OrderSummary buildSummary(Order order, String customerName, List<OrderSummaryLine> lines) {
        throw new UnsupportedOperationException("TODO Paso 4: buildSummary");
    }
}
