package co.com.crediya.solicitudes.domain.model;

import java.math.BigDecimal;

/**
 * Producto de credito. tasaInteres es la tasa MENSUAL en porcentaje (ej. 1.5 = 1.5%).
 */
public record TipoPrestamo(
        Long id,
        String nombre,
        BigDecimal montoMinimo,
        BigDecimal montoMaximo,
        BigDecimal tasaInteres,
        boolean validacionAutomatica) {

    public boolean permiteMonto(BigDecimal monto) {
        return monto.compareTo(montoMinimo) >= 0 && monto.compareTo(montoMaximo) <= 0;
    }
}
