package com.workshop.ordenes.infrastructure.input.adapter.rest.impl;

import com.workshop.ordenes.application.input.port.OrderCommandInputPort;
import com.workshop.ordenes.domain.OrderStatus;
import com.workshop.ordenes.infrastructure.input.adapter.rest.CreateOrderRequest;
import com.workshop.ordenes.infrastructure.input.adapter.rest.CreateOrderResponse;
import com.workshop.ordenes.infrastructure.input.adapter.rest.OrderCommandApi;
import com.workshop.ordenes.infrastructure.input.adapter.rest.OrderStatusResponse;
import com.workshop.ordenes.infrastructure.output.adapter.mapper.OrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

/**
 * ADAPTER DE ENTRADA (HTTP -> puerto de entrada). Sin logica de negocio: traduce request -> dominio,
 * invoca el InputPort y traduce el resultado a response. Depende de la interfaz, nunca del ServiceImpl.
 */
@RestController
@RequiredArgsConstructor
public class OrderCommandController implements OrderCommandApi {

    private final OrderCommandInputPort orderCommandInputPort;
    private final OrderMapper orderMapper;

    @Override
    public Mono<ResponseEntity<CreateOrderResponse>> createOrder(CreateOrderRequest request) {
        return orderCommandInputPort
                .createOrder(request.customerId(), orderMapper.toOrderItems(request.items()))
                .map(orderId -> ResponseEntity.status(HttpStatus.CREATED).body(new CreateOrderResponse(orderId)));
    }

    @Override
    public Mono<ResponseEntity<OrderStatusResponse>> payOrder(String orderId) {
        return orderCommandInputPort.payOrder(orderId)
                .thenReturn(ResponseEntity.ok(new OrderStatusResponse(orderId, OrderStatus.PAID)));
    }

    @Override
    public Mono<ResponseEntity<OrderStatusResponse>> cancelOrder(String orderId) {
        return orderCommandInputPort.cancelOrder(orderId)
                .thenReturn(ResponseEntity.ok(new OrderStatusResponse(orderId, OrderStatus.CANCELLED)));
    }
}
