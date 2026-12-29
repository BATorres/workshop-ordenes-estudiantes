package com.workshop.ordenes.infrastructure.input.adapter.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import reactor.core.publisher.Mono;

/**
 * CONTRATO REST de los Commands. Debe mantenerse alineado con src/main/resources/openapi.yaml
 * (con el generador de OpenAPI esta interfaz se genera sola). La implementacion vive en rest/impl.
 * Verbos: POST crea, PUT cambia el estado de un recurso existente.
 */
public interface OrderCommandApi {

    @PostMapping("/orders")
    Mono<ResponseEntity<CreateOrderResponse>> createOrder(@RequestBody CreateOrderRequest request);

    @PutMapping("/orders/{orderId}/pay")
    Mono<ResponseEntity<OrderStatusResponse>> payOrder(@PathVariable("orderId") String orderId);

    @PutMapping("/orders/{orderId}/cancel")
    Mono<ResponseEntity<OrderStatusResponse>> cancelOrder(@PathVariable("orderId") String orderId);
}
