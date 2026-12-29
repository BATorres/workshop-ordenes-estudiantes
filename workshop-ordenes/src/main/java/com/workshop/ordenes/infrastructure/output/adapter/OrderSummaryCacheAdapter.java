package com.workshop.ordenes.infrastructure.output.adapter;

import com.workshop.ordenes.application.output.port.OrderSummaryOutputPort;
import com.workshop.ordenes.domain.OrderSummary;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** ADAPTER DE SALIDA del Read Model de ordenes (en memoria; en produccion seria otra tabla, Redis, Mongo...). */
@Component
public class OrderSummaryCacheAdapter implements OrderSummaryOutputPort {

    private final Map<String, OrderSummary> summaries = new ConcurrentHashMap<>();

    @Override
    public Mono<OrderSummary> saveSummary(OrderSummary summary) {
        return Mono.fromSupplier(() -> {
            summaries.put(summary.getOrderId(), summary);
            return summary;
        });
    }

    @Override
    public Mono<OrderSummary> findSummaryByOrderId(String orderId) {
        return Mono.defer(() -> Mono.justOrEmpty(summaries.get(orderId)));
    }

    @Override
    public Flux<OrderSummary> findSummariesByCustomerId(String customerId) {
        return Flux.defer(() -> Flux.fromIterable(List.copyOf(summaries.values())))
                .filter(summary -> summary.getCustomerId().equals(customerId));
    }
}
