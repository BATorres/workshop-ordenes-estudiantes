package com.workshop.ordenes.infrastructure.input.adapter.scheduler;

import com.workshop.ordenes.application.input.port.OrderProjectionInputPort;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

/**
 * ADAPTER DE ENTRADA que dispara la proyeccion periodicamente.
 * Se apaga con workshop.projector.enabled=false (Paso 6): el bean directamente no se crea.
 * Devuelve un Mono: Spring lo suscribe y espera a que termine antes de programar la siguiente ejecucion.
 */
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "workshop.projector.enabled", havingValue = "true", matchIfMissing = true)
public class OrderProjectorSchedulerAdapter {

    private final OrderProjectionInputPort orderProjectionInputPort;

    @Scheduled(fixedDelayString = "${workshop.projector.interval-ms:2000}")
    public Mono<Void> projectPendingEvents() {
        return orderProjectionInputPort.projectPendingEvents();
    }
}
