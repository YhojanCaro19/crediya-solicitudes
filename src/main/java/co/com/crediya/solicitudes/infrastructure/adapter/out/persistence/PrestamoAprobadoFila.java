package co.com.crediya.solicitudes.infrastructure.adapter.out.persistence;

import java.math.BigDecimal;

public record PrestamoAprobadoFila(String email, BigDecimal monto, Integer plazo, BigDecimal tasaInteres) {
}
