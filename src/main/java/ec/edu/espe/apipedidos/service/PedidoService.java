package ec.edu.espe.apipedidos.service;

import java.time.Duration;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

import org.springframework.stereotype.Service;

import ec.edu.espe.apipedidos.exception.PedidoNoEncontradoException;
import ec.edu.espe.apipedidos.model.Pedido;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class PedidoService {

    public static final Predicate<Pedido> APROBADO_DESDE_100 =
            pedido -> Pedido.APROBADO.equals(pedido.getEstado()) && pedido.getTotal() >= 100;

    public static final Function<Pedido, String> CLIENTE_EN_MAYUSCULAS =
            pedido -> pedido.getCliente().toUpperCase();

    public static final Consumer<Pedido> MOSTRAR_RESUMEN =
            pedido -> System.out.printf("Pedido %d | %-13s | %8.2f | %s%n",
                    pedido.getId(), pedido.getCliente(), pedido.getTotal(), pedido.getEstado());

    private final List<Pedido> pedidos = List.of(
            new Pedido(1L, "Mateo Salazar", 180.00, Pedido.APROBADO),
            new Pedido(2L, "Valeria Cando", 100.00, Pedido.APROBADO),
            new Pedido(3L, "Mateo Salazar", 245.75, Pedido.APROBADO),
            new Pedido(4L, "Jorge Tapia", 62.40, Pedido.PENDIENTE),
            new Pedido(5L, "Daniela Ortiz", 320.00, Pedido.PENDIENTE),
            new Pedido(6L, "Valeria Cando", 38.90, Pedido.PENDIENTE));

    private final Supplier<String> mensajeEstado =
            () -> "Servicio de pedidos listo con " + pedidos.size() + " pedidos en memoria";

    public PedidoService() {
        System.out.println(mensajeEstado.get());
        pedidos.forEach(MOSTRAR_RESUMEN);
    }

    public List<String> clientesAprobados() {
        return pedidos.stream()
                .filter(APROBADO_DESDE_100)
                .map(CLIENTE_EN_MAYUSCULAS)
                .distinct()
                .sorted()
                .toList();
    }

    public Flux<Pedido> listar() {
        return Flux.fromIterable(pedidos);
    }

    public Flux<Pedido> listarAprobados() {
        return Flux.fromIterable(pedidos)
                .filter(APROBADO_DESDE_100);
    }

    public Mono<Pedido> buscarPorId(Long id) {
        return Flux.fromIterable(pedidos)
                .filter(pedido -> pedido.getId().equals(id))
                .next()
                .switchIfEmpty(Mono.error(() -> new PedidoNoEncontradoException(id)));
    }

    public Flux<Pedido> eventos() {
        return Flux.fromIterable(pedidos)
                .delayElements(Duration.ofSeconds(1));
    }

    public String mensajeEstado() {
        return mensajeEstado.get();
    }

    public List<Pedido> pedidosOriginales() {
        return pedidos;
    }
}
