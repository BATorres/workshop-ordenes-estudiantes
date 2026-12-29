package com.workshop.ordenes.application.output.port;

import com.workshop.ordenes.domain.CustomerStats;
import reactor.core.publisher.Mono;

/** PUERTO DE SALIDA: persistencia del Read Model de acumulados por cliente. */
public interface CustomerStatsOutputPort {

    Mono<CustomerStats> findStatsByCustomerId(String customerId);

    Mono<CustomerStats> saveStats(CustomerStats stats);
}
