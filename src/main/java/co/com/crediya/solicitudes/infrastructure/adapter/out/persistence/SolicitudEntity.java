package co.com.crediya.solicitudes.infrastructure.adapter.out.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Table("solicitud")
public record SolicitudEntity(
        @Id @Column("id_solicitud") Long id,
        BigDecimal monto,
        Integer plazo,
        String email,
        @Column("documento_identidad") String documentoIdentidad,
        @Column("id_estado") Integer idEstado,
        @Column("id_tipo_prestamo") Long idTipoPrestamo,
        @Column("fecha_creacion") LocalDateTime fechaCreacion) {
}
