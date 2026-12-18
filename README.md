# API reactiva de pedidos

Taller individual 2.1 de Programación Avanzada (NRC 36759). API REST con Spring Boot 4.2 y Spring WebFlux que consulta pedidos guardados en memoria, sin base de datos.

## Requisitos

- JDK 21
- Maven Wrapper incluido (`mvnw`), no hace falta instalar Maven

## Ejecución

```
.\mvnw.cmd spring-boot:run
```

La API queda en `http://localhost:8080`.

| Método | Ruta | Respuesta |
|---|---|---|
| GET | `/api/pedidos` | `Flux<Pedido>` con los seis pedidos |
| GET | `/api/pedidos/aprobados` | `Flux<Pedido>` con los APROBADOS de total >= 100 |
| GET | `/api/pedidos/{id}` | `Mono<Pedido>`; 404 si el id no existe |
| GET | `/api/pedidos/eventos` | SSE (`text/event-stream`), un pedido por segundo |
| GET | `/api/pedidos/clientes` | Clientes aprobados >= 100 en mayúsculas, ordenados y sin repetir |

El archivo `peticiones.http` tiene las seis solicitudes listas para el cliente HTTP de IntelliJ IDEA, que muestra los eventos del SSE a medida que llegan. Desde una terminal también sirve:

```
curl.exe -N http://localhost:8080/api/pedidos/eventos
```

## Pruebas

```
.\mvnw.cmd test
```

- `PedidoServiceTest`: cuatro pruebas unitarias del servicio con JUnit 5, patrón AAA y `StepVerifier`.
- `PedidoControllerIntegrationTest`: dos pruebas de integración HTTP con `WebTestClient` (200 en `/aprobados` y 404 en un id inexistente).

## Estructura

```
src/main/java/ec/edu/espe/apipedidos
├── ApiPedidosApplication.java
├── model/Pedido.java
├── service/PedidoService.java
├── controller/PedidoController.java
└── exception/
    ├── PedidoNoEncontradoException.java
    ├── ErrorResponse.java
    └── GlobalExceptionHandler.java
```
