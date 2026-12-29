package com.workshop.ordenes.infrastructure.output.adapter;

import com.workshop.ordenes.application.output.port.OrderOutputPort;
import com.workshop.ordenes.domain.Order;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ADAPTER DE SALIDA del Write Model. Simula Redis con un ConcurrentHashMap.
 * Para usar Redis de verdad: inyectar ReactiveRedisTemplate<String, Order> y reemplazar el cuerpo de
 * cada metodo; ni los puertos ni los casos de uso cambian.
 */
@Component
public class OrderCacheAdapter implements OrderOutputPort {

    private final Map<String, Order> orders = new ConcurrentHashMap<>();

    @Override
    public Mono<Order> saveOrder(Order order) {
        return Mono.fromSupplier(() -> {
            orders.put(order.getId(), order);
            return order;
        });
    }

    @Override
    public Mono<Order> findOrderById(String orderId) {
        return Mono.defer(() -> Mono.justOrEmpty(orders.get(orderId)));
    }

    @Override
    public Flux<Order> findAllOrders() {
        return Flux.defer(() -> Flux.fromIterable(List.copyOf(orders.values())));
    }
}
