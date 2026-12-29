package com.workshop.ordenes.support;

import com.workshop.ordenes.application.service.OrderCommandServiceImpl;
import com.workshop.ordenes.application.service.OrderProjectionServiceImpl;
import com.workshop.ordenes.application.service.OrderQueryServiceImpl;
import com.workshop.ordenes.application.service.OrderSummaryAssembler;
import com.workshop.ordenes.domain.OrderEvent;
import com.workshop.ordenes.domain.OrderItem;
import com.workshop.ordenes.infrastructure.output.adapter.CatalogAdapter;
import com.workshop.ordenes.infrastructure.output.adapter.CustomerStatsCacheAdapter;
import com.workshop.ordenes.infrastructure.output.adapter.DeadLetterCacheAdapter;
import com.workshop.ordenes.infrastructure.output.adapter.OrderCacheAdapter;
import com.workshop.ordenes.infrastructure.output.adapter.OrderSummaryCacheAdapter;
import com.workshop.ordenes.infrastructure.output.adapter.OutboxCacheAdapter;

import java.util.List;

/**
 * Arma el hexagono a mano, SIN Spring: casos de uso + adapters en memoria.
 * Que esto sea posible (tests unitarios rapidos, sin contexto) es una ventaja de la arquitectura hexagonal.
 * El orden de los argumentos coincide con el orden de los campos de cada servicio (@RequiredArgsConstructor).
 */
public class Wiring {
    public final OrderCacheAdapter orderAdapter = new OrderCacheAdapter();
    public final CatalogAdapter catalogAdapter = new CatalogAdapter();
    public final OutboxCacheAdapter outboxAdapter = new OutboxCacheAdapter();
    public final OrderSummaryCacheAdapter summaryAdapter = new OrderSummaryCacheAdapter();
    public final CustomerStatsCacheAdapter statsAdapter = new CustomerStatsCacheAdapter();
    public final DeadLetterCacheAdapter deadLetterAdapter = new DeadLetterCacheAdapter();

    public final OrderCommandServiceImpl commands =
            new OrderCommandServiceImpl(orderAdapter, catalogAdapter, outboxAdapter);
    public final OrderQueryServiceImpl queries =
            new OrderQueryServiceImpl(orderAdapter, summaryAdapter, statsAdapter);
    public final OrderSummaryAssembler assembler = new OrderSummaryAssembler(catalogAdapter);
    public final OrderProjectionServiceImpl projection = new OrderProjectionServiceImpl(
            outboxAdapter, orderAdapter, summaryAdapter, statsAdapter, deadLetterAdapter, assembler);

    /** Crea una orden de c1 con 2 mouse (p1, 15 c/u) = total 30. Devuelve el orderId. */
    public String createDefaultOrder() {
        return commands.createOrder("c1", List.of(OrderItem.of("p1", 2))).block();
    }

    /** Saca (y remueve) los eventos pendientes de la outbox, para inspeccionarlos en un test. */
    public List<OrderEvent> pollPendingEvents() {
        return outboxAdapter.pollPendingEvents().collectList().block();
    }
}
