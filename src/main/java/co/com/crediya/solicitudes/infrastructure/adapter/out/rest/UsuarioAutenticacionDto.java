package co.com.crediya.solicitudes.infrastructure.adapter.out.rest;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import java.math.BigDecimal;

/** Lo que responde AUTENTICACION en GET /api/v1/usuarios (solo los campos necesarios). */
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record UsuarioAutenticacionDto(String correoElectronico, String nombres, String apellidos,
                                      BigDecimal salarioBase) {
}
