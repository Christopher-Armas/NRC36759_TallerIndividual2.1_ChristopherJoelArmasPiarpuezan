package ec.edu.espe.apipedidos.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ec.edu.espe.apipedidos.exception.PedidoNoEncontradoException;
import ec.edu.espe.apipedidos.model.Pedido;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

class PedidoServiceTest {

    private PedidoService pedidoService;

    @BeforeEach
    void prepararServicio() {
        pedidoService = new PedidoService();
    }

    @Test
    void filtraAprobadosConTotalDesde100() {
        // Arrange
        double totalMinimo = 100;

        // Act
        Flux<Pedido> aprobados = pedidoService.listarAprobados();

        // Assert
        StepVerifier.create(aprobados)
                .assertNext(p -> assertEquals(1L, p.getId()))
                .assertNext(p -> assertEquals(2L, p.getId()))
                .assertNext(p -> assertEquals(3L, p.getId()))
                .thenConsumeWhile(p -> Pedido.APROBADO.equals(p.getEstado()) && p.getTotal() >= totalMinimo)
                .verifyComplete();
    }

    @Test
    void excluyePedidoPendiente() {
        // Arrange
        Pedido pendiente = pedidoService.pedidosOriginales().get(4);

        // Act
        Mono<List<Pedido>> aprobados = pedidoService.listarAprobados().collectList();

        // Assert
        assertEquals(Pedido.PENDIENTE, pendiente.getEstado());
        assertEquals(320.00, pendiente.getTotal());
        StepVerifier.create(aprobados)
                .assertNext(lista -> assertFalse(lista.contains(pendiente)))
                .verifyComplete();
    }

    @Test
    void ordenaClientesSinDuplicados() {
        // Arrange
        List<Pedido> originales = pedidoService.pedidosOriginales();
        int tamanoOriginal = originales.size();

        // Act
        List<String> clientes = pedidoService.clientesAprobados();

        // Assert
        assertEquals(List.of("MATEO SALAZAR", "VALERIA CANDO"), clientes);
        assertEquals(tamanoOriginal, originales.size());
        assertTrue(originales.stream().anyMatch(p -> p.getCliente().equals("Mateo Salazar")));
    }

    @Test
    void idInexistenteGeneraError() {
        // Arrange
        Long idInexistente = 99L;

        // Act
        Mono<Pedido> resultado = pedidoService.buscarPorId(idInexistente);

        // Assert
        StepVerifier.create(resultado)
                .expectErrorMatches(error -> error instanceof PedidoNoEncontradoException
                        && error.getMessage().equals("No existe un pedido con id 99"))
                .verify();
    }
}
