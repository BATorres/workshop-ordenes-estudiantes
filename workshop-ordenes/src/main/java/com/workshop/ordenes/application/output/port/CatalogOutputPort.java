package com.workshop.ordenes.application.output.port;

import com.workshop.ordenes.domain.Customer;
import com.workshop.ordenes.domain.Product;
import reactor.core.publisher.Mono;

/** PUERTO DE SALIDA: consulta a un servicio externo de clientes y productos (simulado con CatalogAdapter). */
public interface CatalogOutputPort {

    /** Mono vacio si el cliente no existe. */
    Mono<Customer> findCustomerById(String customerId);

    /** Mono vacio si el producto no existe. */
    Mono<Product> findProductById(String productId);
}
