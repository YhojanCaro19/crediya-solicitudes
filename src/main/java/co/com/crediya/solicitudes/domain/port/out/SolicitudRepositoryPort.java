package co.com.crediya.solicitudes.domain.port.out;

import co.com.crediya.solicitudes.domain.model.FiltroSolicitudes;
import co.com.crediya.solicitudes.domain.model.PrestamoAprobado;
import co.com.crediya.solicitudes.domain.model.Solicitud;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;

public interface SolicitudRepositoryPort {

    Mono<Solicitud> guardar(Solicitud solicitud);

    Flux<Solicitud> buscar(FiltroSolicitudes filtro);

    Mono<Long> contar(FiltroSolicitudes filtro);

    Flux<PrestamoAprobado> buscarAprobadasPorEmails(Collection<String> emails);
}
