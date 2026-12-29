package com.workshop.ordenes.util;

import com.workshop.ordenes.domain.OrderEvent;
import lombok.experimental.UtilityClass;
import org.slf4j.Logger;

/**
 * Utilidades de logging y trazabilidad. Con @UtilityClass todos los metodos son estaticos:
 * se usan como LogUtil.logCommandExecuted(log, ...). Un solo formato de log para todo el servicio.
 */
@UtilityClass
public class LogUtil {

    public void logCommandExecuted(Logger log, String commandName, String orderId) {
        log.info("[command] {} ejecutado - orderId={}", commandName, orderId);
    }

    public void logEventProjected(Logger log, OrderEvent event) {
        log.info("[projector] evento proyectado - eventId={} type={} orderId={}",
                event.getEventId(), event.getType(), event.getOrderId());
    }

    public void logDuplicateEventSkipped(Logger log, OrderEvent event) {
        log.warn("[projector] evento duplicado ignorado (idempotencia) - eventId={}", event.getEventId());
    }

    public void logProjectionFailure(Logger log, OrderEvent event, Throwable error) {
        log.error("[projector] error proyectando evento - eventId={} type={} causa={}",
                event.getEventId(), event.getType(), error.getMessage());
    }
}
