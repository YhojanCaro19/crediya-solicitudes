package co.com.crediya.solicitudes.infrastructure.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.List;

public class JwtAutenticacionFilter implements WebFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAutenticacionFilter.class);
    private static final String PREFIJO = "Bearer ";

    private final JwtValidador jwtValidador;

    public JwtAutenticacionFilter(JwtValidador jwtValidador) {
        this.jwtValidador = jwtValidador;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String header = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith(PREFIJO)) {
            return chain.filter(exchange);
        }
        String token = header.substring(PREFIJO.length());
        return jwtValidador.validar(token)
                .map(usuario -> {
                    var autenticacion = new UsernamePasswordAuthenticationToken(usuario, token,
                            List.of(new SimpleGrantedAuthority("ROLE_" + usuario.rol())));
                    return chain.filter(exchange)
                            .contextWrite(ReactiveSecurityContextHolder.withAuthentication(autenticacion));
                })
                .orElseGet(() -> {
                    log.warn("Token JWT invalido o expirado en {}", exchange.getRequest().getPath());
                    return chain.filter(exchange);
                });
    }
}
