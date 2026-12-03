package co.com.crediya.solicitudes.domain.model;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/**
 * Cuota fija mensual (sistema frances de amortizacion):
 *
 *   Cuota = P * i * (1 + i)^n / ((1 + i)^n - 1)
 *
 * P = monto, i = tasa de interes mensual (en decimal), n = plazo en meses.
 */
public final class CalculadoraCuota {

    private static final MathContext PRECISION = MathContext.DECIMAL64;
    private static final BigDecimal CIEN = BigDecimal.valueOf(100);

    private CalculadoraCuota() {
    }

    public static BigDecimal cuotaMensual(BigDecimal monto, BigDecimal tasaMensualPorcentaje, int plazoMeses) {
        if (plazoMeses <= 0) {
            throw new IllegalArgumentException("El plazo debe ser mayor a cero");
        }
        if (tasaMensualPorcentaje.signum() == 0) {
            return monto.divide(BigDecimal.valueOf(plazoMeses), 2, RoundingMode.HALF_UP);
        }
        BigDecimal i = tasaMensualPorcentaje.divide(CIEN, PRECISION);
        BigDecimal factor = BigDecimal.ONE.add(i).pow(plazoMeses, PRECISION);
        BigDecimal numerador = monto.multiply(i).multiply(factor);
        BigDecimal denominador = factor.subtract(BigDecimal.ONE);
        return numerador.divide(denominador, 2, RoundingMode.HALF_UP);
    }
}
