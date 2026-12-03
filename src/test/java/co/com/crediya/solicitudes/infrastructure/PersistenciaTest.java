package co.com.crediya.solicitudes.infrastructure;

import co.com.crediya.solicitudes.TestData;
import co.com.crediya.solicitudes.domain.model.EstadoSolicitud;
import co.com.crediya.solicitudes.domain.model.FiltroSolicitudes;
import co.com.crediya.solicitudes.infrastructure.adapter.out.persistence.PrestamoAprobadoFila;
import co.com.crediya.solicitudes.infrastructure.adapter.out.persistence.SolicitudEntity;
import co.com.crediya.solicitudes.infrastructure.adapter.out.persistence.SolicitudPersistenceAdapter;
import co.com.crediya.solicitudes.infrastructure.adapter.out.persistence.SolicitudR2dbcRepository;
import co.com.crediya.solicitudes.infrastructure.adapter.out.persistence.TipoPrestamoEntity;
import co.com.crediya.solicitudes.infrastructure.adapter.out.persistence.TipoPrestamoPersistenceAdapter;
import co.com.crediya.solicitudes.infrastructure.adapter.out.persistence.TipoPrestamoR2dbcRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.data.relational.core.query.Query;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class PersistenciaTest {

    private final SolicitudR2dbcRepository repository = mock(SolicitudR2dbcRepository.class);
    private final R2dbcEntityTemplate template = mock(R2dbcEntityTemplate.class);
    private final SolicitudPersistenceAdapter adapter = new SolicitudPersistenceAdapter(repository, template);

    private SolicitudEntity entidad() {
        return new SolicitudEntity(10L, new BigDecimal("5000000"), 24, TestData.EMAIL, TestData.DOCUMENTO,
                1, 1L, LocalDateTime.now());
    }

    @Test
    void guardaLaSolicitud() {
        when(repository.save(any())).thenReturn(Mono.just(entidad()));

        StepVerifier.create(adapter.guardar(TestData.solicitudNueva().nuevaPara(TestData.EMAIL)))
                .expectNextMatches(s -> s.id() == 10L && s.estado() == EstadoSolicitud.PENDIENTE_REVISION)
                .verifyComplete();
    }

    @Test
    void buscaYCuentaConFiltrosYPaginacion() {
        var filtro = new FiltroSolicitudes(EstadoSolicitud.PENDIENTE_REVISION, TestData.EMAIL, 1L, 2, 5);
        when(template.select(any(Query.class), eq(SolicitudEntity.class))).thenReturn(Flux.just(entidad()));
        when(template.count(any(Query.class), eq(SolicitudEntity.class))).thenReturn(Mono.just(1L));

        StepVerifier.create(adapter.buscar(filtro)).expectNextCount(1).verifyComplete();
        StepVerifier.create(adapter.contar(filtro)).expectNext(1L).verifyComplete();

        ArgumentCaptor<Query> captor = ArgumentCaptor.forClass(Query.class);
        verify(template).select(captor.capture(), eq(SolicitudEntity.class));
        assertThat(captor.getValue().getLimit()).isEqualTo(5);
        assertThat(captor.getValue().getOffset()).isEqualTo(10);
        assertThat(captor.getValue().getCriteria().orElseThrow().toString())
                .contains("id_estado", "email", "id_tipo_prestamo");
    }

    @Test
    void buscaPrestamosAprobados() {
        when(repository.buscarPorEstadoYEmails(4, Set.of(TestData.EMAIL))).thenReturn(Flux.just(
                new PrestamoAprobadoFila(TestData.EMAIL, new BigDecimal("1000000"), 12, BigDecimal.ONE)));

        StepVerifier.create(adapter.buscarAprobadasPorEmails(Set.of(TestData.EMAIL)))
                .expectNextMatches(p -> p.cuotaMensual().compareTo(new BigDecimal("88848.79")) == 0)
                .verifyComplete();
        StepVerifier.create(adapter.buscarAprobadasPorEmails(List.of())).verifyComplete();
    }

    @Test
    void tiposDePrestamo() {
        var repo = mock(TipoPrestamoR2dbcRepository.class);
        var tipoAdapter = new TipoPrestamoPersistenceAdapter(repo);
        var entidad = new TipoPrestamoEntity(1L, "LIBRE_INVERSION", BigDecimal.ONE, BigDecimal.TEN,
                BigDecimal.ONE, null);
        when(repo.findById(1L)).thenReturn(Mono.just(entidad));
        when(repo.findAll()).thenReturn(Flux.just(entidad));

        StepVerifier.create(tipoAdapter.buscarPorId(1L))
                .expectNextMatches(t -> !t.validacionAutomatica())
                .verifyComplete();
        StepVerifier.create(tipoAdapter.buscarTodos()).expectNextCount(1).verifyComplete();
        verifyNoInteractions(template);
    }
}
