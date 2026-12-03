package co.com.crediya.solicitudes.infrastructure.adapter.in.web;

import co.com.crediya.solicitudes.domain.model.EstadoSolicitud;
import co.com.crediya.solicitudes.domain.model.FiltroSolicitudes;
import co.com.crediya.solicitudes.domain.model.Pagina;
import co.com.crediya.solicitudes.domain.model.Solicitud;
import co.com.crediya.solicitudes.domain.model.SolicitudRevision;
import co.com.crediya.solicitudes.domain.port.in.ListarSolicitudesRevisionUseCase;
import co.com.crediya.solicitudes.domain.port.in.RegistrarSolicitudUseCase;
import co.com.crediya.solicitudes.infrastructure.adapter.in.web.dto.ErrorResponse;
import co.com.crediya.solicitudes.infrastructure.adapter.in.web.dto.RegistrarSolicitudRequest;
import co.com.crediya.solicitudes.infrastructure.adapter.in.web.dto.SolicitudResponse;
import co.com.crediya.solicitudes.infrastructure.security.UsuarioAutenticado;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.reactive.TransactionalOperator;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/solicitud")
@Tag(name = "Solicitudes", description = "HU-2 Registrar solicitud y HU-4 Listado para revision manual")
public class SolicitudController {

    private static final Logger log = LoggerFactory.getLogger(SolicitudController.class);

    private final RegistrarSolicitudUseCase registrarSolicitudUseCase;
    private final ListarSolicitudesRevisionUseCase listarSolicitudesUseCase;
    private final TransactionalOperator transaccion;

    public SolicitudController(RegistrarSolicitudUseCase registrarSolicitudUseCase,
                               ListarSolicitudesRevisionUseCase listarSolicitudesUseCase,
                               TransactionalOperator transaccion) {
        this.registrarSolicitudUseCase = registrarSolicitudUseCase;
        this.listarSolicitudesUseCase = listarSolicitudesUseCase;
        this.transaccion = transaccion;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar solicitud de prestamo", description = "Solo rol CLIENTE y solo para si mismo.")
    @ApiResponse(responseCode = "201", description = "Solicitud creada en estado Pendiente de revision")
    @ApiResponse(responseCode = "400", description = "Datos invalidos o tipo de prestamo inexistente",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "401", description = "Sin token o token invalido")
    @ApiResponse(responseCode = "403", description = "No es CLIENTE o el documento no es el suyo")
    public Mono<SolicitudResponse> registrar(@RequestBody RegistrarSolicitudRequest request,
                                             @AuthenticationPrincipal UsuarioAutenticado cliente) {
        log.info("Nueva solicitud de prestamo de {} tipo={} monto={}", cliente.correo(),
                request.idTipoPrestamo(), request.monto());
        Solicitud solicitud = new Solicitud(null, request.monto(), request.plazo(), null,
                request.documentoIdentidad(), request.idTipoPrestamo(), null, null);
        return registrarSolicitudUseCase.registrar(solicitud, cliente.correo(), cliente.documento())
                .as(transaccion::transactional)
                .map(SolicitudResponse::desde)
                .doOnSuccess(s -> log.info("Solicitud registrada id={} estado={}", s.idSolicitud(), s.estado()))
                .doOnError(e -> log.warn("Registro de solicitud fallido: {}", e.getMessage()));
    }

    @GetMapping
    @Operation(summary = "Listado de solicitudes para revision manual", description = "Solo rol ASESOR. "
            + "Paginado y filtrable por estado, email y tipo de prestamo.")
    @ApiResponse(responseCode = "200", description = "Pagina de solicitudes")
    @ApiResponse(responseCode = "403", description = "El rol no es ASESOR")
    @ApiResponse(responseCode = "502", description = "AUTENTICACION no respondio")
    public Mono<Pagina<SolicitudRevision>> listar(
            @Parameter(description = "PENDIENTE_REVISION, RECHAZADA o REVISION_MANUAL. Vacio = los tres")
            @RequestParam(name = "estado", required = false) EstadoSolicitud estado,
            @RequestParam(name = "email", required = false) String email,
            @RequestParam(name = "id_tipo_prestamo", required = false) Long idTipoPrestamo,
            @RequestParam(name = "pagina", defaultValue = "0") int pagina,
            @RequestParam(name = "tamano", defaultValue = "10") int tamano) {
        log.info("Listado de revision estado={} email={} tipo={} pagina={} tamano={}",
                estado, email, idTipoPrestamo, pagina, tamano);
        return Mono.fromCallable(() -> new FiltroSolicitudes(estado, email, idTipoPrestamo, pagina, tamano))
                .flatMap(listarSolicitudesUseCase::listar)
                .doOnSuccess(p -> log.info("Listado devuelto: {} de {} solicitudes",
                        p.contenido().size(), p.totalElementos()));
    }
}
