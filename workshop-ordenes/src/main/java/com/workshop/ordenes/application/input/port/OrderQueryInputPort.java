package com.workshop.ordenes.application.input.port;

import com.workshop.ordenes.domain.CustomerStats;
import com.workshop.ordenes.domain.Order;
import com.workshop.ordenes.domain.OrderSummary;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * PUERTO DE ENTRADA (Queries): operaciones de SOLO LECTURA. No validan reglas ni modifican nada.
 * Un Mono vacio significa "no encontrado": el adapter REST lo traduce a 404.
 */
public interface OrderQueryInputPort {

    /** Lee del Write Model (fuente de verdad): disponible al instante despues de un command. */
    Mono<Order> getOrderById(String orderId);

    /** Lee del Read Model: vacio hasta que el projector procese el evento (consistencia eventual). */
    Mono<OrderSummary> getOrderSummaryById(String orderId);

    /** Lee del Read Model. */
    Flux<OrderSummary> getOrderSummariesByCustomer(String customerId);

    /** Lee del Read Model. */
    Mono<CustomerStats> getCustomerStats(String customerId);
}
