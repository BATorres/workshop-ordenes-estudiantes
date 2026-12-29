package com.workshop.ordenes.domain;

import lombok.Builder;
import lombok.Value;

/** Cliente que realiza ordenes. Se consulta a traves del CatalogOutputPort (API externa simulada). */
@Value
@Builder
public class Customer {
    String id;
    String name;
}
