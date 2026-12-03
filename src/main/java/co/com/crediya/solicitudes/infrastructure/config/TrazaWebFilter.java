package co.com.crediya.solicitudes.infrastructure.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Log de traza: cada peticion recibe un X-Trace-Id y se registra metodo, ruta, estado y duracion.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TrazaWebFilter implements WebFilter {

    public static final String HEADER_TRAZA = "X-Trace-Id";
    private static final Logger log = LoggerFactory.getLogger(TrazaWebFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String idTraza = exchange.getRequest().getHeaders().getFirst(HEADER_TRAZA);
        if (idTraza == null || idTraza.isBlank()) {
            idTraza = UUID.randomUUID().toString();
        }
        final String traza = idTraza;
        long inicio = System.currentTimeMillis();
        String metodo = exchange.getRequest().getMethod().name();
        String ruta = exchange.getRequest().getPath().value();
        exchange.getResponse().getHeaders().add(HEADER_TRAZA, traza);
        log.info("[traza={}] --> {} {}", traza, metodo, ruta);
        return chain.filter(exchange)
                .doFinally(senal -> log.info("[traza={}] <-- {} {} estado={} tiempo={}ms", traza, metodo, ruta,
                        exchange.getResponse().getStatusCode(), System.currentTimeMillis() - inicio));
    }
}
