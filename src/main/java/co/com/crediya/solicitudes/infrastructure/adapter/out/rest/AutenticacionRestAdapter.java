package co.com.crediya.solicitudes.infrastructure.adapter.out.rest;

import co.com.crediya.solicitudes.domain.exception.ServicioExternoException;
import co.com.crediya.solicitudes.domain.model.InformacionSolicitante;
import co.com.crediya.solicitudes.domain.port.out.SolicitanteConsultaPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Collection;

/**
 * Adaptador de salida HTTP hacia AUTENTICACION. Reenvia el token del asesor que hizo la peticion.
 */
public class AutenticacionRestAdapter implements SolicitanteConsultaPort {

    private static final Logger log = LoggerFactory.getLogger(AutenticacionRestAdapter.class);
    private static final String RUTA_USUARIOS = "/api/v1/usuarios";

    private final WebClient webClient;
    private final Duration timeout;

    public AutenticacionRestAdapter(WebClient webClient, Duration timeout) {
        this.webClient = webClient;
        this.timeout = timeout;
    }

    @Override
    public Flux<InformacionSolicitante> consultarPorEmails(Collection<String> emails) {
        if (emails.isEmpty()) {
            return Flux.empty();
        }
        return tokenActual()
                .flatMapMany(token -> webClient.get()
                        .uri(uri -> uri.path(RUTA_USUARIOS).queryParam("correos", emails.toArray()).build())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .retrieve()
                        .bodyToFlux(UsuarioAutenticacionDto.class))
                .timeout(timeout)
                .map(u -> new InformacionSolicitante(u.correoElectronico(),
                        u.nombres() + " " + u.apellidos(), u.salarioBase()))
                .doOnSubscribe(s -> log.info("Consultando {} solicitantes en AUTENTICACION", emails.size()))
                .onErrorMap(e -> !(e instanceof ServicioExternoException), e -> {
                    log.error("Fallo la consulta a AUTENTICACION: {}", e.getMessage());
                    return new ServicioExternoException(
                            "No fue posible consultar la informacion de los solicitantes");
                });
    }

    private Mono<String> tokenActual() {
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .map(Authentication::getCredentials)
                .cast(String.class)
                .switchIfEmpty(Mono.error(new ServicioExternoException("No hay un token para consultar AUTENTICACION")));
    }
}
