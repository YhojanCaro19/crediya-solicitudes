package co.com.crediya.solicitudes.infrastructure.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Datos de la solicitud de prestamo")
public record RegistrarSolicitudRequest(
        @Schema(example = "1037654321", description = "Debe ser el documento del cliente que inicio sesion")
        String documentoIdentidad,
        @Schema(example = "5000000") BigDecimal monto,
        @Schema(example = "24", description = "Plazo en meses") Integer plazo,
        @Schema(example = "1", description = "1 LIBRE_INVERSION, 2 VEHICULO, 3 VIVIENDA, 4 EDUCACION")
        Long idTipoPrestamo) {
}
