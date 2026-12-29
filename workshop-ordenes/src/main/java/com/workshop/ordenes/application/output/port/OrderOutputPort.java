package com.workshop.ordenes.application.output.port;

import com.workshop.ordenes.domain.Order;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** PUERTO DE SALIDA: persistencia del Write Model. Hoy lo implementa OrderCacheAdapter (en memoria). */
public interface OrderOutputPort {

    Mono<Order> saveOrder(Order order);

    /** Mono vacio si la orden no existe. */
    Mono<Order> findOrderById(String orderId);

    Flux<Order> findAllOrders();
}
