package co.com.crediya.solicitudes.infrastructure;

import co.com.crediya.solicitudes.domain.exception.ServicioExternoException;
import co.com.crediya.solicitudes.infrastructure.adapter.out.rest.AutenticacionRestAdapter;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class AutenticacionRestAdapterTest {

    private static final String JSON = """
            [{"correo_electronico":"juan.perez@correo.com","nombres":"Juan","apellidos":"Perez","salario_base":3500000}]
            """;

    private AutenticacionRestAdapter adapter(HttpStatus estado, AtomicReference<ClientRequest> peticion) {
        WebClient webClient = WebClient.builder()
                .baseUrl("http://autenticacion:8080")
                .exchangeFunction(req -> {
                    peticion.set(req);
                    return Mono.just(ClientResponse.create(estado)
                            .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                            .body(JSON).build());
                })
                .build();
        return new AutenticacionRestAdapter(webClient, Duration.ofSeconds(2));
    }

    @Test
    void consultaLosSolicitantesReenviandoElToken() {
        AtomicReference<ClientRequest> peticion = new AtomicReference<>();
        var auth = new UsernamePasswordAuthenticationToken("asesor", "jwt-del-asesor", List.of());

        StepVerifier.create(adapter(HttpStatus.OK, peticion).consultarPorEmails(List.of("juan.perez@correo.com"))
                        .contextWrite(ReactiveSecurityContextHolder.withAuthentication(auth)))
                .expectNextMatches(s -> s.nombre().equals("Juan Perez")
                        && s.salarioBase().intValue() == 3_500_000)
                .verifyComplete();

        assertThat(peticion.get().headers().getFirst(HttpHeaders.AUTHORIZATION)).isEqualTo("Bearer jwt-del-asesor");
        assertThat(peticion.get().url().toString()).contains("/api/v1/usuarios?correos=juan.perez@correo.com");
    }

    @Test
    void convierteLosErroresDelServicioEnServicioExternoException() {
        var auth = new UsernamePasswordAuthenticationToken("asesor", "jwt", List.of());

        StepVerifier.create(adapter(HttpStatus.INTERNAL_SERVER_ERROR, new AtomicReference<>())
                        .consultarPorEmails(List.of("a@b.co"))
                        .contextWrite(ReactiveSecurityContextHolder.withAuthentication(auth)))
                .expectError(ServicioExternoException.class)
                .verify();
    }

    @Test
    void sinTokenOSinCorreosNoLlamaAlServicio() {
        AtomicReference<ClientRequest> peticion = new AtomicReference<>();
        var adapter = adapter(HttpStatus.OK, peticion);

        StepVerifier.create(adapter.consultarPorEmails(List.of())).verifyComplete();
        StepVerifier.create(adapter.consultarPorEmails(List.of("a@b.co")))
                .expectError(ServicioExternoException.class)
                .verify();
        assertThat(peticion.get()).isNull();
    }
}
