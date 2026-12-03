package co.com.crediya.solicitudes.infrastructure;

import co.com.crediya.solicitudes.TestData;
import co.com.crediya.solicitudes.domain.exception.AccesoDenegadoException;
import co.com.crediya.solicitudes.domain.exception.ServicioExternoException;
import co.com.crediya.solicitudes.domain.exception.ValidacionException;
import co.com.crediya.solicitudes.domain.model.EstadoSolicitud;
import co.com.crediya.solicitudes.domain.model.FiltroSolicitudes;
import co.com.crediya.solicitudes.domain.model.Pagina;
import co.com.crediya.solicitudes.domain.port.in.ConsultarTiposPrestamoUseCase;
import co.com.crediya.solicitudes.domain.port.in.ListarSolicitudesRevisionUseCase;
import co.com.crediya.solicitudes.domain.port.in.RegistrarSolicitudUseCase;
import co.com.crediya.solicitudes.infrastructure.adapter.in.web.ManejadorGlobalExcepciones;
import co.com.crediya.solicitudes.infrastructure.adapter.in.web.SolicitudController;
import co.com.crediya.solicitudes.infrastructure.adapter.in.web.TipoPrestamoController;
import co.com.crediya.solicitudes.infrastructure.adapter.in.web.dto.RegistrarSolicitudRequest;
import co.com.crediya.solicitudes.infrastructure.security.UsuarioAutenticado;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.transaction.reactive.TransactionalOperator;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ControladoresTest {

    private final RegistrarSolicitudUseCase registrar = mock(RegistrarSolicitudUseCase.class);
    private final ListarSolicitudesRevisionUseCase listar = mock(ListarSolicitudesRevisionUseCase.class);
    private final TransactionalOperator transaccion = mock(TransactionalOperator.class);
    private final SolicitudController controller = new SolicitudController(registrar, listar, transaccion);

    @Test
    @SuppressWarnings("unchecked")
    void registraLaSolicitudDelClienteAutenticado() {
        when(transaccion.transactional(any(Mono.class))).thenAnswer(inv -> inv.getArgument(0));
        when(registrar.registrar(any(), eq(TestData.EMAIL), eq(TestData.DOCUMENTO)))
                .thenReturn(Mono.just(TestData.solicitudGuardada()));
        var request = new RegistrarSolicitudRequest(TestData.DOCUMENTO, new BigDecimal("5000000"), 24, 1L);
        var cliente = new UsuarioAutenticado(TestData.EMAIL, TestData.DOCUMENTO, "CLIENTE");

        StepVerifier.create(controller.registrar(request, cliente))
                .expectNextMatches(r -> r.estado().equals("Pendiente de revision") && r.idSolicitud() == 10L)
                .verifyComplete();
    }

    @Test
    void listaConFiltros() {
        when(listar.listar(any(FiltroSolicitudes.class)))
                .thenReturn(Mono.just(Pagina.de(List.of(), 0, 10, 0)));

        StepVerifier.create(controller.listar(EstadoSolicitud.RECHAZADA, null, null, 0, 10))
                .expectNextMatches(p -> p.totalElementos() == 0)
                .verifyComplete();
    }

    @Test
    void listaConPaginacionInvalidaDevuelveErrorDeValidacion() {
        StepVerifier.create(controller.listar(null, null, null, -1, 10))
                .expectError(ValidacionException.class)
                .verify();
        verifyNoInteractions(listar);
    }

    @Test
    void listaTiposDePrestamo() {
        var consultar = mock(ConsultarTiposPrestamoUseCase.class);
        when(consultar.consultarTodos()).thenReturn(Flux.just(TestData.libreInversion()));

        StepVerifier.create(new TipoPrestamoController(consultar).listar()).expectNextCount(1).verifyComplete();
    }

    @Test
    void manejadorTraduceLasExcepciones() {
        var manejador = new ManejadorGlobalExcepciones();
        var request = MockServerHttpRequest.get("/api/v1/solicitud").build();

        assertThat(manejador.validacion(new ValidacionException(List.of("x")), request).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(manejador.entradaInvalida(new ServerWebInputException("x"), request).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(manejador.accesoDenegado(new AccesoDenegadoException("x"), request).getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(manejador.servicioExterno(new ServicioExternoException("x"), request).getStatusCode())
                .isEqualTo(HttpStatus.BAD_GATEWAY);
        assertThat(manejador.integridad(new DataIntegrityViolationException("x"), request).getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);
        var interno = manejador.inesperado(new RuntimeException("secreto"), request);
        assertThat(interno.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(interno.getBody().mensaje()).doesNotContain("secreto");
    }
}
