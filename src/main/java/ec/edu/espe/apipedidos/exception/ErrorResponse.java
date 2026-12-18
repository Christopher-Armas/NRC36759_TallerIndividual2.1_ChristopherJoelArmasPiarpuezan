package ec.edu.espe.apipedidos.exception;

import java.time.LocalDateTime;

public record ErrorResponse(int status, String error, String mensaje, String ruta, LocalDateTime fecha) {
}
