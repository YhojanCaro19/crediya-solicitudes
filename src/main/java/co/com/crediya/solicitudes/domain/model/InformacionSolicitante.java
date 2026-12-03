package co.com.crediya.solicitudes.domain.model;

import java.math.BigDecimal;

/** Datos del solicitante que vienen del microservicio AUTENTICACION. */
public record InformacionSolicitante(String email, String nombre, BigDecimal salarioBase) {
}
