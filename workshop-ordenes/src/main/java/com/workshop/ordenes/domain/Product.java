package com.workshop.ordenes.domain;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;

/** Producto del catalogo. Se consulta a traves del CatalogOutputPort. */
@Value
@Builder
public class Product {
    String id;
    String name;
    BigDecimal price;
}
