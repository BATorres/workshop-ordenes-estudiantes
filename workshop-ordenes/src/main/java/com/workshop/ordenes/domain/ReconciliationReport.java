package com.workshop.ordenes.domain;

import lombok.Value;

import java.util.List;

/** Resultado de comparar Write Model vs Read Model: ordenes que existen en escritura pero no en lectura. */
@Value
public class ReconciliationReport {
    int missingCount;
    List<String> missingOrderIds;
}
