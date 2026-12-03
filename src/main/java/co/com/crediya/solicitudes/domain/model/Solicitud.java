package co.com.crediya.solicitudes.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Solicitud(
        Long id,
        BigDecimal monto,
        Integer plazo,
        String email,
        String documentoIdentidad,
        Long idTipoPrestamo,
        EstadoSolicitud estado,
        LocalDateTime fechaCreacion) {

    /** Crea la solicitud lista para guardar: del solicitante autenticado y en "Pendiente de revision". */
    public Solicitud nuevaPara(String emailSolicitante) {
        return new Solicitud(null, monto, plazo, emailSolicitante, documentoIdentidad, idTipoPrestamo,
                EstadoSolicitud.PENDIENTE_REVISION, LocalDateTime.now());
    }
}
