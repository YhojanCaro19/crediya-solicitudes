package co.com.crediya.solicitudes.domain.port.in;

import co.com.crediya.solicitudes.domain.model.FiltroSolicitudes;
import co.com.crediya.solicitudes.domain.model.Pagina;
import co.com.crediya.solicitudes.domain.model.SolicitudRevision;
import reactor.core.publisher.Mono;

public interface ListarSolicitudesRevisionUseCase {

    Mono<Pagina<SolicitudRevision>> listar(FiltroSolicitudes filtro);
}
