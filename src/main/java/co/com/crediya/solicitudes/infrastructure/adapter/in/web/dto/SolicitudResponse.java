package co.com.crediya.solicitudes.infrastructure.adapter.in.web.dto;

import co.com.crediya.solicitudes.domain.model.Solicitud;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SolicitudResponse(
        Long idSolicitud,
        BigDecimal monto,
        Integer plazo,
        String email,
        String documentoIdentidad,
        Long idTipoPrestamo,
        String estado,
        LocalDateTime fechaCreacion) {

    public static SolicitudResponse desde(Solicitud s) {
        return new SolicitudResponse(s.id(), s.monto(), s.plazo(), s.email(), s.documentoIdentidad(),
                s.idTipoPrestamo(), s.estado().getDescripcion(), s.fechaCreacion());
    }
}
