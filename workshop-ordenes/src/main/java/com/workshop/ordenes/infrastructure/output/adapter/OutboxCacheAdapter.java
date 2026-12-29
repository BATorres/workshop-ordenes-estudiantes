package com.workshop.ordenes.infrastructure.output.adapter;

import com.workshop.ordenes.application.output.port.OutboxOutputPort;
import com.workshop.ordenes.domain.OrderEvent;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * ADAPTER DE SALIDA de la outbox: es el "broker simulado". En produccion seria una tabla outbox
 * escrita en la misma transaccion que el Write Model, o un topic de Kafka/RabbitMQ.
 */
@Component
public class OutboxCacheAdapter implements OutboxOutputPort {

    private final Queue<OrderEvent> pendingEvents = new ConcurrentLinkedQueue<>();
    private final Set<String> processedEventIds = ConcurrentHashMap.newKeySet();

    @Override
    public Mono<Void> publishEvent(OrderEvent event) {
        return Mono.fromRunnable(() -> pendingEvents.add(event));
    }

    @Override
    public Flux<OrderEvent> pollPendingEvents() {
        return Flux.defer(() -> {
            List<OrderEvent> batch = new ArrayList<>();
            OrderEvent event;
            while ((event = pendingEvents.poll()) != null) {
                batch.add(event);
            }
            return Flux.fromIterable(batch);
        });
    }

    @Override
    public Mono<Boolean> isEventProcessed(String eventId) {
        return Mono.fromSupplier(() -> processedEventIds.contains(eventId));
    }

    @Override
    public Mono<Void> markEventAsProcessed(String eventId) {
        return Mono.fromRunnable(() -> processedEventIds.add(eventId));
    }
}
