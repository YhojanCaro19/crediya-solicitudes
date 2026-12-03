package co.com.crediya.solicitudes.infrastructure;

import co.com.crediya.solicitudes.infrastructure.security.JwtAutenticacionFilter;
import co.com.crediya.solicitudes.infrastructure.security.JwtValidador;
import co.com.crediya.solicitudes.infrastructure.security.UsuarioAutenticado;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.Date;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class SeguridadTest {

    static final String SECRETO = "Y3JlZGl5YS1jbGF2ZS1zZWNyZXRhLXBhcmEtZmlybWFyLWxvcy10b2tlbnMtand0LTIwMjY=";
    private final JwtValidador validador = new JwtValidador(SECRETO);

    static String token(String rol, long msHastaExpirar) {
        var builder = Jwts.builder().subject("juan.perez@correo.com").claim("documento", "1037654321")
                .expiration(new Date(System.currentTimeMillis() + msHastaExpirar))
                .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(SECRETO)));
        if (rol != null) {
            builder.claim("rol", rol);
        }
        return builder.compact();
    }

    @Test
    void validaTokensDeAutenticacion() {
        var usuario = validador.validar(token("CLIENTE", 60_000));
        assertThat(usuario).contains(new UsuarioAutenticado("juan.perez@correo.com", "1037654321", "CLIENTE"));
    }

    @Test
    void rechazaTokensInvalidosExpiradosOSinRol() {
        assertThat(validador.validar("basura")).isEmpty();
        assertThat(validador.validar(token("CLIENTE", -60_000))).isEmpty();
        assertThat(validador.validar(token(null, 60_000))).isEmpty();
    }

    @Test
    void filtroAutenticaConTokenValido() {
        var filtro = new JwtAutenticacionFilter(validador);
        String jwt = token("ASESOR", 60_000);
        var exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/api/v1/solicitud")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt));
        AtomicReference<Authentication> capturada = new AtomicReference<>();
        WebFilterChain cadena = ex -> ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication).doOnNext(capturada::set).then();

        StepVerifier.create(filtro.filter(exchange, cadena)).verifyComplete();

        assertThat(capturada.get().getCredentials()).isEqualTo(jwt);
        assertThat(capturada.get().getAuthorities()).extracting("authority").containsExactly("ROLE_ASESOR");
    }

    @Test
    void filtroDejaPasarSinAutenticarCuandoNoHayTokenValido() {
        var filtro = new JwtAutenticacionFilter(validador);
        AtomicReference<Integer> llamadas = new AtomicReference<>(0);
        WebFilterChain cadena = ex -> {
            llamadas.set(llamadas.get() + 1);
            return Mono.empty();
        };

        StepVerifier.create(filtro.filter(MockServerWebExchange.from(MockServerHttpRequest.get("/x")), cadena))
                .verifyComplete();
        StepVerifier.create(filtro.filter(MockServerWebExchange.from(MockServerHttpRequest.get("/x")
                .header(HttpHeaders.AUTHORIZATION, "Bearer x")), cadena)).verifyComplete();
        assertThat(llamadas.get()).isEqualTo(2);
    }
}
