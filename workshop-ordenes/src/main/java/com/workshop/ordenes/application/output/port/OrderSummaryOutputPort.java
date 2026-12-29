package com.workshop.ordenes.application.output.port;

import com.workshop.ordenes.domain.OrderSummary;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** PUERTO DE SALIDA: persistencia del Read Model de ordenes. */
public interface OrderSummaryOutputPort {

    /** Inserta o reemplaza el resumen (clave: orderId). */
    Mono<OrderSummary> saveSummary(OrderSummary summary);

    Mono<OrderSummary> findSummaryByOrderId(String orderId);

    Flux<OrderSummary> findSummariesByCustomerId(String customerId);
}
