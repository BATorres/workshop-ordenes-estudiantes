package com.workshop.ordenes.infrastructure.input.adapter.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * CONTRATO REST de las Queries. Alineado con src/main/resources/openapi.yaml.
 * Un recurso no encontrado se responde con 404 (Mono vacio -> ResponseEntity.notFound()).
 */
public interface OrderQueryApi {

    @GetMapping("/orders/{orderId}")
    Mono<ResponseEntity<OrderResponse>> getOrderById(@PathVariable("orderId") String orderId);

    @GetMapping("/orders/{orderId}/summary")
    Mono<ResponseEntity<OrderSummaryResponse>> getOrderSummaryById(@PathVariable("orderId") String orderId);

    @GetMapping("/customers/{customerId}/orders")
    Flux<OrderSummaryResponse> getOrderSummariesByCustomer(@PathVariable("customerId") String customerId);

    @GetMapping("/customers/{customerId}/stats")
    Mono<ResponseEntity<CustomerStatsResponse>> getCustomerStats(@PathVariable("customerId") String customerId);
}
