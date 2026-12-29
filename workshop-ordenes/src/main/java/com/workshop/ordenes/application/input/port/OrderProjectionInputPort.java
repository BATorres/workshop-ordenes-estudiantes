package com.workshop.ordenes.application.input.port;

import com.workshop.ordenes.domain.DeadLetter;
import com.workshop.ordenes.domain.OrderEvent;
import com.workshop.ordenes.domain.ReconciliationReport;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * PUERTO DE ENTRADA (sincronizacion Write Model -> Read Model).
 * Quien lo dispara es un adapter de entrada: un scheduler, un consumer de broker o un endpoint de debug.
 * El caso de uso no sabe cual de ellos lo invoco.
 */
public interface OrderProjectionInputPort {

    /** Drena la outbox y proyecta cada evento pendiente al Read Model. */
    Mono<Void> projectPendingEvents();

    /**
     * Proyecta un evento puntual (asi lo llamaria un consumer de Kafka/RabbitMQ).
     * Nunca termina en error: si la proyeccion falla, el evento va a la Dead Letter Queue.
     */
    Mono<Void> projectEvent(OrderEvent event);

    /** Compara Write Model vs Read Model y reporta las ordenes que nunca llegaron al Read Model. */
    Mono<ReconciliationReport> findOrdersMissingFromReadModel();

    /** Eventos que fallaron al proyectarse. */
    Flux<DeadLetter> findDeadLetters();
}
