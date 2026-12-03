package co.com.crediya.solicitudes.application;

import co.com.crediya.solicitudes.TestData;
import co.com.crediya.solicitudes.application.usecase.RegistrarSolicitudService;
import co.com.crediya.solicitudes.domain.exception.AccesoDenegadoException;
import co.com.crediya.solicitudes.domain.exception.ValidacionException;
import co.com.crediya.solicitudes.domain.model.EstadoSolicitud;
import co.com.crediya.solicitudes.domain.model.Solicitud;
import co.com.crediya.solicitudes.domain.port.out.SolicitudRepositoryPort;
import co.com.crediya.solicitudes.domain.port.out.TipoPrestamoRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegistrarSolicitudServiceTest {

    @Mock
    private SolicitudRepositoryPort solicitudes;
    @Mock
    private TipoPrestamoRepositoryPort tipos;

    private RegistrarSolicitudService service;

    @BeforeEach
    void setUp() {
        service = new RegistrarSolicitudService(solicitudes, tipos);
    }

    @Test
    void registraLaSolicitudPendienteDeRevision() {
        when(tipos.buscarPorId(1L)).thenReturn(Mono.just(TestData.libreInversion()));
        when(solicitudes.guardar(any())).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        StepVerifier.create(service.registrar(TestData.solicitudNueva(), TestData.EMAIL, TestData.DOCUMENTO))
                .expectNextCount(1)
                .verifyComplete();

        ArgumentCaptor<Solicitud> captor = ArgumentCaptor.forClass(Solicitud.class);
        verify(solicitudes).guardar(captor.capture());
        assertThat(captor.getValue().estado()).isEqualTo(EstadoSolicitud.PENDIENTE_REVISION);
        assertThat(captor.getValue().email()).isEqualTo(TestData.EMAIL);
    }

    @Test
    void clienteNoPuedeCrearSolicitudesAOtraPersona() {
        StepVerifier.create(service.registrar(TestData.solicitudNueva(), TestData.EMAIL, "999999"))
                .expectError(AccesoDenegadoException.class)
                .verify();
        verifyNoInteractions(tipos, solicitudes);
    }

    @Test
    void fallaSiElTipoDePrestamoNoExiste() {
        when(tipos.buscarPorId(1L)).thenReturn(Mono.empty());

        StepVerifier.create(service.registrar(TestData.solicitudNueva(), TestData.EMAIL, TestData.DOCUMENTO))
                .expectErrorMatches(e -> e instanceof ValidacionException v
                        && v.getErrores().get(0).contains("no existe"))
                .verify();
        verify(solicitudes, never()).guardar(any());
    }

    @Test
    void fallaSiElMontoNoEstaEnElRangoDelTipo() {
        when(tipos.buscarPorId(1L)).thenReturn(Mono.just(TestData.libreInversion()));
        var muyAlta = new Solicitud(null, new BigDecimal("90000000"), 24, null, TestData.DOCUMENTO, 1L, null, null);

        StepVerifier.create(service.registrar(muyAlta, TestData.EMAIL, TestData.DOCUMENTO))
                .expectError(ValidacionException.class)
                .verify();
        verify(solicitudes, never()).guardar(any());
    }

    @Test
    void fallaConDatosInvalidos() {
        var invalida = new Solicitud(null, null, 0, null, null, null, null, null);

        StepVerifier.create(service.registrar(invalida, TestData.EMAIL, TestData.DOCUMENTO))
                .expectError(ValidacionException.class)
                .verify();
    }
}
