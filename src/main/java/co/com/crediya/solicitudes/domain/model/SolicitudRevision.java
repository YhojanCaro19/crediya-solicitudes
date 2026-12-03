package co.com.crediya.solicitudes.domain.model;

import java.math.BigDecimal;

/** Fila del listado de revision manual (HU-4). */
public record SolicitudRevision(
        Long idSolicitud,
        BigDecimal monto,
        Integer plazo,
        String email,
        String nombre,
        String tipoPrestamo,
        BigDecimal tasaInteres,
        String estadoSolicitud,
        BigDecimal salarioBase,
        BigDecimal deudaTotalMensualSolicitudesAprobadas) {
}
