package co.com.crediya.solicitudes.application.usecase;

import co.com.crediya.solicitudes.domain.model.FiltroSolicitudes;
import co.com.crediya.solicitudes.domain.model.InformacionSolicitante;
import co.com.crediya.solicitudes.domain.model.Pagina;
import co.com.crediya.solicitudes.domain.model.PrestamoAprobado;
import co.com.crediya.solicitudes.domain.model.Solicitud;
import co.com.crediya.solicitudes.domain.model.SolicitudRevision;
import co.com.crediya.solicitudes.domain.model.TipoPrestamo;
import co.com.crediya.solicitudes.domain.port.in.ListarSolicitudesRevisionUseCase;
import co.com.crediya.solicitudes.domain.port.out.SolicitanteConsultaPort;
import co.com.crediya.solicitudes.domain.port.out.SolicitudRepositoryPort;
import co.com.crediya.solicitudes.domain.port.out.TipoPrestamoRepositoryPort;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * HU-4: listado paginado y filtrable de solicitudes para revision manual del asesor.
 * Combina datos propios (solicitud, tipo) con datos del microservicio AUTENTICACION (nombre, salario).
 */
public class ListarSolicitudesRevisionService implements ListarSolicitudesRevisionUseCase {

    private final SolicitudRepositoryPort solicitudRepository;
    private final TipoPrestamoRepositoryPort tipoPrestamoRepository;
    private final SolicitanteConsultaPort solicitanteConsulta;

    public ListarSolicitudesRevisionService(SolicitudRepositoryPort solicitudRepository,
                                            TipoPrestamoRepositoryPort tipoPrestamoRepository,
                                            SolicitanteConsultaPort solicitanteConsulta) {
        this.solicitudRepository = solicitudRepository;
        this.tipoPrestamoRepository = tipoPrestamoRepository;
        this.solicitanteConsulta = solicitanteConsulta;
    }

    @Override
    public Mono<Pagina<SolicitudRevision>> listar(FiltroSolicitudes filtro) {
        return Mono.zip(solicitudRepository.buscar(filtro).collectList(), solicitudRepository.contar(filtro))
                .flatMap(resultado -> enriquecer(resultado.getT1())
                        .map(filas -> Pagina.de(filas, filtro.pagina(), filtro.tamano(), resultado.getT2())));
    }

    private Mono<List<SolicitudRevision>> enriquecer(List<Solicitud> solicitudes) {
        if (solicitudes.isEmpty()) {
            return Mono.just(List.of());
        }
        Set<String> emails = solicitudes.stream().map(Solicitud::email).collect(Collectors.toSet());

        Mono<Map<Long, TipoPrestamo>> tipos = tipoPrestamoRepository.buscarTodos()
                .collectMap(TipoPrestamo::id, Function.identity());
        Mono<Map<String, InformacionSolicitante>> solicitantes = solicitanteConsulta.consultarPorEmails(emails)
                .collectMap(InformacionSolicitante::email, Function.identity());
        Mono<Map<String, BigDecimal>> deudas = solicitudRepository.buscarAprobadasPorEmails(emails)
                .collect(Collectors.groupingBy(PrestamoAprobado::email,
                        Collectors.reducing(BigDecimal.ZERO, PrestamoAprobado::cuotaMensual, BigDecimal::add)));

        return Mono.zip(tipos, solicitantes, deudas)
                .map(datos -> solicitudes.stream()
                        .map(s -> aFila(s, datos.getT1(), datos.getT2(), datos.getT3()))
                        .toList());
    }

    private SolicitudRevision aFila(Solicitud solicitud, Map<Long, TipoPrestamo> tipos,
                                    Map<String, InformacionSolicitante> solicitantes,
                                    Map<String, BigDecimal> deudas) {
        TipoPrestamo tipo = tipos.get(solicitud.idTipoPrestamo());
        InformacionSolicitante solicitante = solicitantes.get(solicitud.email());
        return new SolicitudRevision(
                solicitud.id(),
                solicitud.monto(),
                solicitud.plazo(),
                solicitud.email(),
                solicitante == null ? null : solicitante.nombre(),
                tipo == null ? null : tipo.nombre(),
                tipo == null ? null : tipo.tasaInteres(),
                solicitud.estado().getDescripcion(),
                solicitante == null ? null : solicitante.salarioBase(),
                deudas.getOrDefault(solicitud.email(), BigDecimal.ZERO));
    }
}
