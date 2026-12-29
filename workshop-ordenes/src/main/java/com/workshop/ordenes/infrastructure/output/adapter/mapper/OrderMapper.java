package com.workshop.ordenes.infrastructure.output.adapter.mapper;

import com.workshop.ordenes.domain.CustomerStats;
import com.workshop.ordenes.domain.DeadLetter;
import com.workshop.ordenes.domain.Order;
import com.workshop.ordenes.domain.OrderEvent;
import com.workshop.ordenes.domain.OrderItem;
import com.workshop.ordenes.domain.OrderSummary;
import com.workshop.ordenes.domain.OrderSummaryLine;
import com.workshop.ordenes.domain.ReconciliationReport;
import com.workshop.ordenes.infrastructure.input.adapter.rest.CustomerStatsResponse;
import com.workshop.ordenes.infrastructure.input.adapter.rest.DeadLetterResponse;
import com.workshop.ordenes.infrastructure.input.adapter.rest.DeliverEventRequest;
import com.workshop.ordenes.infrastructure.input.adapter.rest.OrderItemRequest;
import com.workshop.ordenes.infrastructure.input.adapter.rest.OrderItemResponse;
import com.workshop.ordenes.infrastructure.input.adapter.rest.OrderResponse;
import com.workshop.ordenes.infrastructure.input.adapter.rest.OrderSummaryLineResponse;
import com.workshop.ordenes.infrastructure.input.adapter.rest.OrderSummaryResponse;
import com.workshop.ordenes.infrastructure.input.adapter.rest.ReconciliationResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * Mapper MapStruct entre DTOs (request/response) y modelos de dominio. MapStruct genera la
 * implementacion en compilacion (OrderMapperImpl): no hay que escribir codigo de copia campo a campo.
 * Los DTOs nunca salen de la capa REST ni el dominio se serializa directamente.
 */
@Mapper(componentModel = "spring")
public interface OrderMapper {

    // ---- request -> dominio
    OrderItem toOrderItem(OrderItemRequest request);

    List<OrderItem> toOrderItems(List<OrderItemRequest> requests);

    OrderEvent toOrderEvent(DeliverEventRequest request);

    // ---- dominio -> response
    OrderResponse toOrderResponse(Order order);

    OrderItemResponse toOrderItemResponse(OrderItem item);

    OrderSummaryResponse toOrderSummaryResponse(OrderSummary summary);

    OrderSummaryLineResponse toOrderSummaryLineResponse(OrderSummaryLine line);

    CustomerStatsResponse toCustomerStatsResponse(CustomerStats stats);

    @Mapping(source = "event.eventId", target = "eventId")
    @Mapping(source = "event.type", target = "type")
    @Mapping(source = "event.orderId", target = "orderId")
    DeadLetterResponse toDeadLetterResponse(DeadLetter deadLetter);

    ReconciliationResponse toReconciliationResponse(ReconciliationReport report);
}
