package co.com.crediya.solicitudes.application;

import co.com.crediya.solicitudes.TestData;
import co.com.crediya.solicitudes.application.usecase.ConsultarTiposPrestamoService;
import co.com.crediya.solicitudes.application.usecase.ListarSolicitudesRevisionService;
import co.com.crediya.solicitudes.domain.model.EstadoSolicitud;
import co.com.crediya.solicitudes.domain.model.FiltroSolicitudes;
import co.com.crediya.solicitudes.domain.model.InformacionSolicitante;
import co.com.crediya.solicitudes.domain.model.PrestamoAprobado;
import co.com.crediya.solicitudes.domain.model.Solicitud;
import co.com.crediya.solicitudes.domain.port.out.SolicitanteConsultaPort;
import co.com.crediya.solicitudes.domain.port.out.SolicitudRepositoryPort;
import co.com.crediya.solicitudes.domain.port.out.TipoPrestamoRepositoryPort;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ListarSolicitudesRevisionServiceTest {

    private final SolicitudRepositoryPort solicitudes = mock(SolicitudRepositoryPort.class);
    private final TipoPrestamoRepositoryPort tipos = mock(TipoPrestamoRepositoryPort.class);
    private final SolicitanteConsultaPort solicitantes = mock(SolicitanteConsultaPort.class);
    private final ListarSolicitudesRevisionService service =
            new ListarSolicitudesRevisionService(solicitudes, tipos, solicitantes);

    @Test
    void armaElListadoConDatosDelSolicitanteYSuDeuda() {
        var filtro = new FiltroSolicitudes(null, null, null, 0, 10);
        var otra = new Solicitud(11L, new BigDecimal("2000000"), 12, "otro@correo.com", "555555", 1L,
                EstadoSolicitud.REVISION_MANUAL, LocalDateTime.now());
        when(solicitudes.buscar(filtro)).thenReturn(Flux.just(TestData.solicitudGuardada(), otra));
        when(solicitudes.contar(filtro)).thenReturn(Mono.just(2L));
        when(tipos.buscarTodos()).thenReturn(Flux.just(TestData.libreInversion()));
        when(solicitantes.consultarPorEmails(any())).thenReturn(Flux.just(
                new InformacionSolicitante(TestData.EMAIL, "Juan Perez", new BigDecimal("3500000"))));
        when(solicitudes.buscarAprobadasPorEmails(any())).thenReturn(Flux.just(
                new PrestamoAprobado(TestData.EMAIL, new BigDecimal("1000000"), 12, BigDecimal.ONE),
                new PrestamoAprobado(TestData.EMAIL, new BigDecimal("1000000"), 12, BigDecimal.ONE)));

        StepVerifier.create(service.listar(filtro))
                .assertNext(pagina -> {
                    assertThat(pagina.totalElementos()).isEqualTo(2);
                    assertThat(pagina.totalPaginas()).isEqualTo(1);
                    var fila = pagina.contenido().get(0);
                    assertThat(fila.nombre()).isEqualTo("Juan Perez");
                    assertThat(fila.tipoPrestamo()).isEqualTo("LIBRE_INVERSION");
                    assertThat(fila.tasaInteres()).isEqualByComparingTo("1.80");
                    assertThat(fila.estadoSolicitud()).isEqualTo("Pendiente de revision");
                    assertThat(fila.salarioBase()).isEqualByComparingTo("3500000");
                    assertThat(fila.deudaTotalMensualSolicitudesAprobadas()).isEqualByComparingTo("177697.58");
                    var sinDatos = pagina.contenido().get(1);
                    assertThat(sinDatos.nombre()).isNull();
                    assertThat(sinDatos.deudaTotalMensualSolicitudesAprobadas()).isEqualByComparingTo("0");
                })
                .verifyComplete();
    }

    @Test
    void paginaVaciaNoConsultaOtrosServicios() {
        var filtro = new FiltroSolicitudes(EstadoSolicitud.RECHAZADA, null, null, 3, 10);
        when(solicitudes.buscar(filtro)).thenReturn(Flux.empty());
        when(solicitudes.contar(filtro)).thenReturn(Mono.just(0L));

        StepVerifier.create(service.listar(filtro))
                .assertNext(pagina -> assertThat(pagina.contenido()).isEmpty())
                .verifyComplete();
        verifyNoInteractions(solicitantes, tipos);
    }

    @Test
    void consultaLosTiposDePrestamo() {
        when(tipos.buscarTodos()).thenReturn(Flux.just(TestData.libreInversion()));

        StepVerifier.create(new ConsultarTiposPrestamoService(tipos).consultarTodos())
                .expectNextCount(1)
                .verifyComplete();
    }
}
