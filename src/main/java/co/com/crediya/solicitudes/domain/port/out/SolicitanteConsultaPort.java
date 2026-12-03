package co.com.crediya.solicitudes.domain.port.out;

import co.com.crediya.solicitudes.domain.model.InformacionSolicitante;
import reactor.core.publisher.Flux;

import java.util.Collection;

/** Puerto hacia el microservicio AUTENTICACION. */
public interface SolicitanteConsultaPort {

    Flux<InformacionSolicitante> consultarPorEmails(Collection<String> emails);
}
