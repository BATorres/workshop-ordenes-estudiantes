package com.workshop.ordenes.infrastructure.output.adapter;

import com.workshop.ordenes.application.output.port.DeadLetterOutputPort;
import com.workshop.ordenes.domain.DeadLetter;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** ADAPTER DE SALIDA de la Dead Letter Queue (en memoria; en produccion seria un topic .DLQ o una tabla). */
@Component
public class DeadLetterCacheAdapter implements DeadLetterOutputPort {

    private final List<DeadLetter> deadLetters = new CopyOnWriteArrayList<>();

    @Override
    public Mono<DeadLetter> saveDeadLetter(DeadLetter deadLetter) {
        return Mono.fromSupplier(() -> {
            deadLetters.add(deadLetter);
            return deadLetter;
        });
    }

    @Override
    public Flux<DeadLetter> findAllDeadLetters() {
        return Flux.defer(() -> Flux.fromIterable(List.copyOf(deadLetters)));
    }
}
