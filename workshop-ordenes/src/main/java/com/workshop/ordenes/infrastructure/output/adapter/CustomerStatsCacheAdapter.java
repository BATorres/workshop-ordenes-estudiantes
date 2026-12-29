package com.workshop.ordenes.infrastructure.output.adapter;

import com.workshop.ordenes.application.output.port.CustomerStatsOutputPort;
import com.workshop.ordenes.domain.CustomerStats;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** ADAPTER DE SALIDA del Read Model de acumulados por cliente (en memoria). */
@Component
public class CustomerStatsCacheAdapter implements CustomerStatsOutputPort {

    private final Map<String, CustomerStats> statsByCustomer = new ConcurrentHashMap<>();

    @Override
    public Mono<CustomerStats> findStatsByCustomerId(String customerId) {
        return Mono.defer(() -> Mono.justOrEmpty(statsByCustomer.get(customerId)));
    }

    @Override
    public Mono<CustomerStats> saveStats(CustomerStats stats) {
        return Mono.fromSupplier(() -> {
            statsByCustomer.put(stats.getCustomerId(), stats);
            return stats;
        });
    }
}
