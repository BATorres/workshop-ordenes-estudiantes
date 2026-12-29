package com.workshop.ordenes.domain;

import lombok.Builder;
import lombok.Value;

/** Linea de una orden en el Write Model: referencia al producto solo por id (modelo normalizado). */
@Value
@Builder
public class OrderItem {
    String productId;
    int quantity;

    public static OrderItem of(String productId, int quantity) {
        return OrderItem.builder().productId(productId).quantity(quantity).build();
    }
}
