package ec.edu.espe.apipedidos.controller;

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
    void aprobadosResponde200() {
        webTestClient.get().uri("/api/pedidos/aprobados")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(3)
                .jsonPath("$[0].estado").isEqualTo("APROBADO")
                .jsonPath("$[1].estado").isEqualTo("APROBADO")
                .jsonPath("$[2].estado").isEqualTo("APROBADO")
                .jsonPath("$[1].total").isEqualTo(100.0);
    }

    @Test
    void idInexistenteResponde404() {
        webTestClient.get().uri("/api/pedidos/99")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.status").isEqualTo(404)
                .jsonPath("$.mensaje").isEqualTo("No existe un pedido con id 99");
    }
}
