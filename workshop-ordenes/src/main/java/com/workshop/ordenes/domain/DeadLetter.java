package com.workshop.ordenes.domain;

import lombok.Builder;
import lombok.Value;

/** Evento que fallo al proyectarse, guardado junto con el motivo para poder analizarlo o reintentarlo. */
@Value
@Builder
public class DeadLetter {
    OrderEvent event;
    String errorMessage;
}
