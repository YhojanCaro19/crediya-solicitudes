package co.com.crediya.solicitudes.domain.model;

import java.math.BigDecimal;

public record PrestamoAprobado(String email, BigDecimal monto, Integer plazo, BigDecimal tasaInteres) {

    public BigDecimal cuotaMensual() {
        return CalculadoraCuota.cuotaMensual(monto, tasaInteres, plazo);
    }
}
