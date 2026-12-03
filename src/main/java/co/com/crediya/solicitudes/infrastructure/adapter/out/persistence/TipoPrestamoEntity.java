package co.com.crediya.solicitudes.infrastructure.adapter.out.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;

@Table("tipo_prestamo")
public record TipoPrestamoEntity(
        @Id @Column("id_tipo_prestamo") Long id,
        String nombre,
        @Column("monto_minimo") BigDecimal montoMinimo,
        @Column("monto_maximo") BigDecimal montoMaximo,
        @Column("tasa_interes") BigDecimal tasaInteres,
        @Column("validacion_automatica") Boolean validacionAutomatica) {
}
