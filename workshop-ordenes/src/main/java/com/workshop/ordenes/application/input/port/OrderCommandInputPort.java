package com.workshop.ordenes.application.input.port;

import com.workshop.ordenes.domain.OrderItem;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * PUERTO DE ENTRADA (Commands): operaciones que CAMBIAN el estado del sistema.
 * Un command no devuelve datos del Read Model: a lo sumo el id de lo creado.
 */
public interface OrderCommandInputPort {

    /** Crea una orden PENDING y emite ORDER_CREATED. Devuelve el id de la orden creada. */
    Mono<String> createOrder(String customerId, List<OrderItem> items);

    /** Paga una orden PENDING y emite ORDER_PAID. */
    Mono<Void> payOrder(String orderId);

    /** Cancela una orden PENDING y emite ORDER_CANCELLED. */
    Mono<Void> cancelOrder(String orderId);
}
