package co.com.crediya.solicitudes.infrastructure.config;

import co.com.crediya.solicitudes.infrastructure.adapter.in.web.dto.ErrorResponse;
import co.com.crediya.solicitudes.infrastructure.security.JwtAutenticacionFilter;
import co.com.crediya.solicitudes.infrastructure.security.JwtValidador;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    private static final String RUTA_SOLICITUD = "/api/v1/solicitud";

    @Bean
    public SecurityWebFilterChain cadenaSeguridad(ServerHttpSecurity http, JwtValidador jwtValidador,
                                                  ObjectMapper objectMapper) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .securityContextRepository(NoOpServerSecurityContextRepository.getInstance())
                .authorizeExchange(rutas -> rutas
                        .pathMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**",
                                "/webjars/**", "/actuator/health/**").permitAll()
                        .pathMatchers(HttpMethod.POST, RUTA_SOLICITUD).hasRole("CLIENTE")
                        .pathMatchers(HttpMethod.GET, RUTA_SOLICITUD).hasRole("ASESOR")
                        .anyExchange().authenticated())
                .exceptionHandling(errores -> errores
                        .authenticationEntryPoint((exchange, e) -> escribirError(exchange, objectMapper,
                                HttpStatus.UNAUTHORIZED, "Debe iniciar sesion con un token valido"))
                        .accessDeniedHandler((exchange, e) -> escribirError(exchange, objectMapper,
                                HttpStatus.FORBIDDEN, "Su rol no tiene permiso para esta accion")))
                .addFilterAt(new JwtAutenticacionFilter(jwtValidador), SecurityWebFiltersOrder.AUTHENTICATION)
                .build();
    }

    private Mono<Void> escribirError(ServerWebExchange exchange, ObjectMapper objectMapper,
                                     HttpStatus estado, String mensaje) {
        var respuesta = exchange.getResponse();
        respuesta.setStatusCode(estado);
        respuesta.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        ErrorResponse cuerpo = ErrorResponse.de(estado, mensaje, List.of(),
                exchange.getRequest().getPath().value());
        try {
            byte[] bytes = objectMapper.writeValueAsBytes(cuerpo);
            return respuesta.writeWith(Mono.just(respuesta.bufferFactory().wrap(bytes)));
        } catch (Exception e) {
            return respuesta.setComplete();
        }
    }
}
