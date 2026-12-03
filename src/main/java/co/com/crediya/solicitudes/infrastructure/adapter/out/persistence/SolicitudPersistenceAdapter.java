package co.com.crediya.solicitudes.infrastructure.adapter.out.persistence;

import co.com.crediya.solicitudes.domain.model.EstadoSolicitud;
import co.com.crediya.solicitudes.domain.model.FiltroSolicitudes;
import co.com.crediya.solicitudes.domain.model.PrestamoAprobado;
import co.com.crediya.solicitudes.domain.model.Solicitud;
import co.com.crediya.solicitudes.domain.port.out.SolicitudRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.data.relational.core.query.Criteria;
import org.springframework.data.relational.core.query.Query;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;

@Component
public class SolicitudPersistenceAdapter implements SolicitudRepositoryPort {

    private static final Logger log = LoggerFactory.getLogger(SolicitudPersistenceAdapter.class);

    private final SolicitudR2dbcRepository repository;
    private final R2dbcEntityTemplate template;

    public SolicitudPersistenceAdapter(SolicitudR2dbcRepository repository, R2dbcEntityTemplate template) {
        this.repository = repository;
        this.template = template;
    }

    @Override
    public Mono<Solicitud> guardar(Solicitud solicitud) {
        return repository.save(aEntidad(solicitud))
                .map(SolicitudPersistenceAdapter::aDominio)
                .doOnSuccess(s -> log.info("Solicitud guardada en BD id={}", s.id()));
    }

    @Override
    public Flux<Solicitud> buscar(FiltroSolicitudes filtro) {
        Query consulta = Query.query(criterios(filtro))
                .sort(Sort.by(Sort.Direction.DESC, "fecha_creacion"))
                .limit(filtro.tamano())
                .offset(filtro.desplazamiento());
        return template.select(consulta, SolicitudEntity.class).map(SolicitudPersistenceAdapter::aDominio);
    }

    @Override
    public Mono<Long> contar(FiltroSolicitudes filtro) {
        return template.count(Query.query(criterios(filtro)), SolicitudEntity.class);
    }

    @Override
    public Flux<PrestamoAprobado> buscarAprobadasPorEmails(Collection<String> emails) {
        if (emails.isEmpty()) {
            return Flux.empty();
        }
        return repository.buscarPorEstadoYEmails(EstadoSolicitud.APROBADA.getId(), emails)
                .map(f -> new PrestamoAprobado(f.email(), f.monto(), f.plazo(), f.tasaInteres()));
    }

    static Criteria criterios(FiltroSolicitudes filtro) {
        Criteria criterios = Criteria.where("id_estado")
                .in(filtro.estados().stream().map(EstadoSolicitud::getId).toList());
        if (filtro.email() != null) {
            criterios = criterios.and("email").is(filtro.email());
        }
        if (filtro.idTipoPrestamo() != null) {
            criterios = criterios.and("id_tipo_prestamo").is(filtro.idTipoPrestamo());
        }
        return criterios;
    }

    static SolicitudEntity aEntidad(Solicitud s) {
        return new SolicitudEntity(s.id(), s.monto(), s.plazo(), s.email(), s.documentoIdentidad(),
                s.estado().getId(), s.idTipoPrestamo(), s.fechaCreacion());
    }

    static Solicitud aDominio(SolicitudEntity e) {
        return new Solicitud(e.id(), e.monto(), e.plazo(), e.email(), e.documentoIdentidad(),
                e.idTipoPrestamo(), EstadoSolicitud.desdeId(e.idEstado()), e.fechaCreacion());
    }
}
