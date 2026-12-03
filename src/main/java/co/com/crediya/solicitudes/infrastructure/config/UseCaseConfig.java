package co.com.crediya.solicitudes.infrastructure.config;

import co.com.crediya.solicitudes.application.usecase.ConsultarTiposPrestamoService;
import co.com.crediya.solicitudes.application.usecase.ListarSolicitudesRevisionService;
import co.com.crediya.solicitudes.application.usecase.RegistrarSolicitudService;
import co.com.crediya.solicitudes.domain.port.in.ConsultarTiposPrestamoUseCase;
import co.com.crediya.solicitudes.domain.port.in.ListarSolicitudesRevisionUseCase;
import co.com.crediya.solicitudes.domain.port.in.RegistrarSolicitudUseCase;
import co.com.crediya.solicitudes.domain.port.out.SolicitanteConsultaPort;
import co.com.crediya.solicitudes.domain.port.out.SolicitudRepositoryPort;
import co.com.crediya.solicitudes.domain.port.out.TipoPrestamoRepositoryPort;
import co.com.crediya.solicitudes.infrastructure.adapter.out.rest.AutenticacionRestAdapter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;

@Configuration
public class UseCaseConfig {

    @Bean
    public SolicitanteConsultaPort solicitanteConsultaPort(WebClient.Builder builder,
                                                           @Value("${servicios.autenticacion.url}") String url,
                                                           @Value("${servicios.autenticacion.timeout-ms}") long ms) {
        return new AutenticacionRestAdapter(builder.baseUrl(url).build(), Duration.ofMillis(ms));
    }

    @Bean
    public RegistrarSolicitudUseCase registrarSolicitudUseCase(SolicitudRepositoryPort solicitudes,
                                                               TipoPrestamoRepositoryPort tipos) {
        return new RegistrarSolicitudService(solicitudes, tipos);
    }

    @Bean
    public ListarSolicitudesRevisionUseCase listarSolicitudesRevisionUseCase(SolicitudRepositoryPort solicitudes,
                                                                             TipoPrestamoRepositoryPort tipos,
                                                                             SolicitanteConsultaPort solicitantes) {
        return new ListarSolicitudesRevisionService(solicitudes, tipos, solicitantes);
    }

    @Bean
    public ConsultarTiposPrestamoUseCase consultarTiposPrestamoUseCase(TipoPrestamoRepositoryPort tipos) {
        return new ConsultarTiposPrestamoService(tipos);
    }
}
