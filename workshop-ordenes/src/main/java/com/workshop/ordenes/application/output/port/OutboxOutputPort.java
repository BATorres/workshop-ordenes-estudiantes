package com.workshop.ordenes.application.output.port;

import com.workshop.ordenes.domain.OrderEvent;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * PUERTO DE SALIDA: outbox de eventos. Es el "broker simulado": los Commands publican y el projector consume.
 * Tambien recuerda que eventIds ya se procesaron, para la idempotencia.
 */
public interface OutboxOutputPort {

    Mono<Void> publishEvent(OrderEvent event);

    /** Devuelve los eventos pendientes y los remueve de la outbox. */
    Flux<OrderEvent> pollPendingEvents();

    Mono<Boolean> isEventProcessed(String eventId);

    Mono<Void> markEventAsProcessed(String eventId);
}
