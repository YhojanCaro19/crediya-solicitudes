package co.com.crediya.solicitudes.infrastructure.adapter.out.persistence;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

import java.util.Collection;

public interface SolicitudR2dbcRepository extends ReactiveCrudRepository<SolicitudEntity, Long> {

    @Query("""
            SELECT s.email, s.monto, s.plazo, t.tasa_interes
            FROM solicitud s
            JOIN tipo_prestamo t ON t.id_tipo_prestamo = s.id_tipo_prestamo
            WHERE s.id_estado = :idEstado AND s.email IN (:emails)
            """)
    Flux<PrestamoAprobadoFila> buscarPorEstadoYEmails(Integer idEstado, Collection<String> emails);
}
