package com.workshop.ordenes.domain;

import lombok.Builder;
import lombok.Value;

/**
 * Evento publicado en la outbox. El eventId es unico por evento y es la clave de la idempotencia:
 * si el broker entrega dos veces el mismo eventId, el projector debe aplicarlo una sola vez.
 */
@Value
@Builder
public class OrderEvent {
    String eventId;
    OrderEventType type;
    String orderId;
}
