package com.workshop.ordenes;

import com.workshop.ordenes.application.input.port.OrderProjectionInputPort;
import com.workshop.ordenes.infrastructure.input.adapter.rest.CreateOrderRequest;
import com.workshop.ordenes.infrastructure.input.adapter.rest.CreateOrderResponse;
import com.workshop.ordenes.infrastructure.input.adapter.rest.OrderItemRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.util.List;

/**
 * Paso 6: consistencia eventual de punta a punta por HTTP (WebFlux). El scheduler esta apagado
 * (workshop.projector.enabled=false), asi que la ventana de inconsistencia se puede observar a voluntad.
 */
@SpringBootTest(properties = "workshop.projector.enabled=false")
@AutoConfigureWebTestClient
class Paso6ConsistencyTest {

    @Autowired
    WebTestClient webTestClient;

    @Autowired
    OrderProjectionInputPort orderProjectionInputPort;

    @Test
    void createdSeguidoDe404_hastaQueElProjectorCorra() {
        CreateOrderRequest request =
                new CreateOrderRequest("c1", List.of(new OrderItemRequest("p2", 1)));

        CreateOrderResponse created = webTestClient.post().uri("/orders")
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(CreateOrderResponse.class).returnResult().getResponseBody();
        String orderId = created.orderId();

        // Write Model: ya esta.
        webTestClient.get().uri("/orders/{id}", orderId).exchange().expectStatus().isOk();
        // Read Model: todavia no.
        webTestClient.get().uri("/orders/{id}/summary", orderId).exchange().expectStatus().isNotFound();

        orderProjectionInputPort.projectPendingEvents().block();

        webTestClient.get().uri("/orders/{id}/summary", orderId).exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.customerName").isEqualTo("Ana Torres")
                .jsonPath("$.status").isEqualTo("PENDING");
    }

    @Test
    void erroresDeNegocio_seTraducenAStatusHttp() {
        webTestClient.post().uri("/orders")
                .bodyValue(new CreateOrderRequest("no-existe", List.of()))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody().jsonPath("$.error").isEqualTo("Customer not found");

        webTestClient.put().uri("/orders/nope/pay").exchange().expectStatus().isNotFound();
    }
}
