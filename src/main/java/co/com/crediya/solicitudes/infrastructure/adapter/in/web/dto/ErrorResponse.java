package co.com.crediya.solicitudes.infrastructure.adapter.in.web.dto;

import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.List;

/** Formato unico de error: el usuario de la API nunca recibe un stacktrace. */
public record ErrorResponse(
        LocalDateTime fecha,
        int estado,
        String error,
        String mensaje,
        List<String> detalles,
        String ruta) {

    public static ErrorResponse de(HttpStatus estado, String mensaje, List<String> detalles, String ruta) {
        return new ErrorResponse(LocalDateTime.now(), estado.value(), estado.getReasonPhrase(),
                mensaje, detalles, ruta);
    }
}
