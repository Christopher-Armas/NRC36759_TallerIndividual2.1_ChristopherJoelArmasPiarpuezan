package ec.edu.espe.apipedidos.exception;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ServerWebExchange;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(PedidoNoEncontradoException.class)
    public ResponseEntity<ErrorResponse> manejarNoEncontrado(PedidoNoEncontradoException ex,
                                                             ServerWebExchange exchange) {
        HttpStatus estado = HttpStatus.NOT_FOUND;
        ErrorResponse cuerpo = new ErrorResponse(estado.value(), estado.getReasonPhrase(), ex.getMessage(),
                exchange.getRequest().getPath().value(), LocalDateTime.now());
        return ResponseEntity.status(estado).body(cuerpo);
    }
}
