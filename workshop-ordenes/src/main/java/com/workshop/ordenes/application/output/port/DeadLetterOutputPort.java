package com.workshop.ordenes.application.output.port;

import com.workshop.ordenes.domain.DeadLetter;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** PUERTO DE SALIDA: Dead Letter Queue donde quedan los eventos que no se pudieron proyectar. */
public interface DeadLetterOutputPort {

    Mono<DeadLetter> saveDeadLetter(DeadLetter deadLetter);

    Flux<DeadLetter> findAllDeadLetters();
}
