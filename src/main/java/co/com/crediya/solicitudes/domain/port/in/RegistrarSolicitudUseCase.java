package co.com.crediya.solicitudes.domain.port.in;

import co.com.crediya.solicitudes.domain.model.Solicitud;
import reactor.core.publisher.Mono;

public interface RegistrarSolicitudUseCase {

    Mono<Solicitud> registrar(Solicitud solicitud, String emailSolicitante, String documentoSolicitante);
}
