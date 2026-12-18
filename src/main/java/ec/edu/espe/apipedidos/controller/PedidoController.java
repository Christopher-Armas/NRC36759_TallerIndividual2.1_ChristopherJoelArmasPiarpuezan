package ec.edu.espe.apipedidos.controller;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ec.edu.espe.apipedidos.model.Pedido;
import ec.edu.espe.apipedidos.service.PedidoService;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping
    public Flux<Pedido> listar() {
        return pedidoService.listar();
    }

    @GetMapping("/aprobados")
    public Flux<Pedido> listarAprobados() {
        return pedidoService.listarAprobados();
    }

    @GetMapping("/clientes")
    public Mono<List<String>> clientesAprobados() {
        return Mono.fromSupplier(pedidoService::clientesAprobados);
    }

    @GetMapping(value = "/eventos", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<Pedido>> eventos() {
        return pedidoService.eventos()
                .map(pedido -> ServerSentEvent.builder(pedido)
                        .id(String.valueOf(pedido.getId()))
                        .event("pedido")
                        .build());
    }

    @GetMapping("/{id}")
    public Mono<Pedido> buscarPorId(@PathVariable Long id) {
        return pedidoService.buscarPorId(id);
    }
}
