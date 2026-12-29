package com.workshop.ordenes.infrastructure.input.adapter.rest.impl;

import com.workshop.ordenes.application.input.port.OrderQueryInputPort;
import com.workshop.ordenes.infrastructure.input.adapter.rest.CustomerStatsResponse;
import com.workshop.ordenes.infrastructure.input.adapter.rest.OrderQueryApi;
import com.workshop.ordenes.infrastructure.input.adapter.rest.OrderResponse;
import com.workshop.ordenes.infrastructure.input.adapter.rest.OrderSummaryResponse;
import com.workshop.ordenes.infrastructure.output.adapter.mapper.OrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** ADAPTER DE ENTRADA de las Queries: Mono vacio del caso de uso => 404. */
@RestController
@RequiredArgsConstructor
public class OrderQueryController implements OrderQueryApi {

    private final OrderQueryInputPort orderQueryInputPort;
    private final OrderMapper orderMapper;

    @Override
    public Mono<ResponseEntity<OrderResponse>> getOrderById(String orderId) {
        return orderQueryInputPort.getOrderById(orderId)
                .map(orderMapper::toOrderResponse)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().<OrderResponse>build());
    }

    @Override
    public Mono<ResponseEntity<OrderSummaryResponse>> getOrderSummaryById(String orderId) {
        return orderQueryInputPort.getOrderSummaryById(orderId)
                .map(orderMapper::toOrderSummaryResponse)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().<OrderSummaryResponse>build());
    }

    @Override
    public Flux<OrderSummaryResponse> getOrderSummariesByCustomer(String customerId) {
        return orderQueryInputPort.getOrderSummariesByCustomer(customerId)
                .map(orderMapper::toOrderSummaryResponse);
    }

    @Override
    public Mono<ResponseEntity<CustomerStatsResponse>> getCustomerStats(String customerId) {
        return orderQueryInputPort.getCustomerStats(customerId)
                .map(orderMapper::toCustomerStatsResponse)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().<CustomerStatsResponse>build());
    }
}
