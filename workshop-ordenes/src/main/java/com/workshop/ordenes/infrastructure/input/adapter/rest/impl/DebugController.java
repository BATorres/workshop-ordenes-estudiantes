package com.workshop.ordenes.infrastructure.input.adapter.rest.impl;

import com.workshop.ordenes.application.input.port.OrderProjectionInputPort;
import com.workshop.ordenes.infrastructure.input.adapter.rest.DeadLetterResponse;
import com.workshop.ordenes.infrastructure.input.adapter.rest.DeliverEventRequest;
import com.workshop.ordenes.infrastructure.input.adapter.rest.ReconciliationResponse;
import com.workshop.ordenes.infrastructure.output.adapter.mapper.OrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * Endpoints de debug del workshop (solo para el laboratorio). POST /_debug/events se comporta como
 * un consumer de broker: entrega un evento al projector, incluso uno duplicado o defectuoso.
 */
@RestController
@RequestMapping("/_debug")
@RequiredArgsConstructor
public class DebugController {

    private final OrderProjectionInputPort orderProjectionInputPort;
    private final OrderMapper orderMapper;

    @PostMapping("/events")
    public Mono<Map<String, String>> deliverEvent(@RequestBody DeliverEventRequest request) {
        return orderProjectionInputPort.projectEvent(orderMapper.toOrderEvent(request))
                .thenReturn(Map.of("delivered", request.eventId()));
    }

    @GetMapping("/dead-letters")
    public Flux<DeadLetterResponse> findDeadLetters() {
        return orderProjectionInputPort.findDeadLetters().map(orderMapper::toDeadLetterResponse);
    }

    @GetMapping("/reconcile")
    public Mono<ReconciliationResponse> findOrdersMissingFromReadModel() {
        return orderProjectionInputPort.findOrdersMissingFromReadModel().map(orderMapper::toReconciliationResponse);
    }
}
