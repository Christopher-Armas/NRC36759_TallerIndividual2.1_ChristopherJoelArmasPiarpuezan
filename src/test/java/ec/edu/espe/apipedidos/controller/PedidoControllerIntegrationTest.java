package ec.edu.espe.apipedidos.controller;

import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class PedidoControllerIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    @Test
    @DisplayName("GET /api/pedidos/aprobados responde 200 con 3 pedidos")
    void aprobadosResponde200() {
        webTestClient.get().uri("/api/pedidos/aprobados")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(3)
                .jsonPath("$[*].estado").value(estados ->
                        assertFalse(estados.toString().contains("PENDIENTE")))
                .jsonPath("$[1].total").isEqualTo(100.0);
    }

    @Test
    @DisplayName("GET /api/pedidos/99 responde 404")
    void idInexistenteResponde404() {
        webTestClient.get().uri("/api/pedidos/{id}", 99)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.status").isEqualTo(404)
                .jsonPath("$.mensaje").isEqualTo("No existe un pedido con id 99");
    }
}
