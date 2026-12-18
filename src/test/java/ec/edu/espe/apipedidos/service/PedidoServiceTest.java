package ec.edu.espe.apipedidos.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ec.edu.espe.apipedidos.exception.PedidoNoEncontradoException;
import ec.edu.espe.apipedidos.model.Pedido;
import reactor.test.StepVerifier;

class PedidoServiceTest {

    private PedidoService pedidoService;

    @BeforeEach
    void prepararServicio() {
        pedidoService = new PedidoService();
    }

    @Test
    @DisplayName("a) Filtra los pedidos APROBADOS con total >= 100")
    void filtraAprobadosConTotalDesde100() {
        // Arrange
        double totalMinimo = 100;

        // Act
        var aprobados = pedidoService.listarAprobados();

        // Assert
        StepVerifier.create(aprobados)
                .assertNext(p -> assertEquals(1L, p.getId()))
                .assertNext(p -> assertEquals(2L, p.getId()))
                .assertNext(p -> assertEquals(3L, p.getId()))
                .thenConsumeWhile(p -> Pedido.APROBADO.equals(p.getEstado()) && p.getTotal() >= totalMinimo)
                .verifyComplete();
    }

    @Test
    @DisplayName("b) Excluye un pedido PENDIENTE aunque su total sea alto")
    void excluyePedidoPendiente() {
        // Arrange
        Pedido pendiente = new Pedido(99L, "Daniela Ortiz", 320.00, Pedido.PENDIENTE);

        // Act
        boolean cumple = PedidoService.APROBADO_DESDE_100.test(pendiente);
        var idsAprobados = pedidoService.listarAprobados().map(Pedido::getId).collectList();

        // Assert
        assertFalse(cumple);
        StepVerifier.create(idsAprobados)
                .assertNext(ids -> assertFalse(ids.contains(5L)))
                .verifyComplete();
    }

    @Test
    @DisplayName("c) Ordena los clientes y elimina los nombres duplicados")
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
    @DisplayName("d) Un id inexistente produce PedidoNoEncontradoException")
    void idInexistenteGeneraError() {
        // Arrange
        Long idInexistente = 99L;

        // Act
        var resultado = pedidoService.buscarPorId(idInexistente);

        // Assert
        StepVerifier.create(resultado)
                .expectErrorMatches(error -> error instanceof PedidoNoEncontradoException
                        && error.getMessage().equals("No existe un pedido con id 99"))
                .verify();
    }
}
