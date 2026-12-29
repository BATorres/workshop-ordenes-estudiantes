package com.workshop.ordenes.infrastructure.output.adapter;

import com.workshop.ordenes.application.output.port.CatalogOutputPort;
import com.workshop.ordenes.domain.Customer;
import com.workshop.ordenes.domain.Product;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.Map;

/**
 * ADAPTER DE SALIDA que simula una API externa de catalogo. Datos semilla:
 * cliente c1 (Ana Torres) y productos p1 (Mouse, 15) y p2 (Teclado, 45).
 * En un proyecto real aqui va un WebClient (configurado en ApiClientConfiguration) que llama a otro servicio.
 */
@Component
public class CatalogAdapter implements CatalogOutputPort {

    private final Map<String, Customer> customers = Map.of(
            "c1", Customer.builder().id("c1").name("Ana Torres").build());

    private final Map<String, Product> products = Map.of(
            "p1", Product.builder().id("p1").name("Mouse").price(new BigDecimal("15")).build(),
            "p2", Product.builder().id("p2").name("Teclado").price(new BigDecimal("45")).build());

    @Override
    public Mono<Customer> findCustomerById(String customerId) {
        return Mono.defer(() -> Mono.justOrEmpty(customers.get(customerId)));
    }

    @Override
    public Mono<Product> findProductById(String productId) {
        return Mono.defer(() -> Mono.justOrEmpty(products.get(productId)));
    }
}
