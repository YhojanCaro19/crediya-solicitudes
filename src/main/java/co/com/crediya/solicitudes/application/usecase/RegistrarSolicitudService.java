package co.com.crediya.solicitudes.application.usecase;

import co.com.crediya.solicitudes.domain.exception.AccesoDenegadoException;
import co.com.crediya.solicitudes.domain.exception.ValidacionException;
import co.com.crediya.solicitudes.domain.model.Solicitud;
import co.com.crediya.solicitudes.domain.model.SolicitudValidador;
import co.com.crediya.solicitudes.domain.model.TipoPrestamo;
import co.com.crediya.solicitudes.domain.port.in.RegistrarSolicitudUseCase;
import co.com.crediya.solicitudes.domain.port.out.SolicitudRepositoryPort;
import co.com.crediya.solicitudes.domain.port.out.TipoPrestamoRepositoryPort;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * HU-2: un cliente registra su propia solicitud. Queda en "Pendiente de revision".
 */
public class RegistrarSolicitudService implements RegistrarSolicitudUseCase {

    private final SolicitudRepositoryPort solicitudRepository;
    private final TipoPrestamoRepositoryPort tipoPrestamoRepository;

    public RegistrarSolicitudService(SolicitudRepositoryPort solicitudRepository,
                                     TipoPrestamoRepositoryPort tipoPrestamoRepository) {
        this.solicitudRepository = solicitudRepository;
        this.tipoPrestamoRepository = tipoPrestamoRepository;
    }

    @Override
    public Mono<Solicitud> registrar(Solicitud solicitud, String emailSolicitante, String documentoSolicitante) {
        return Mono.fromRunnable(() -> validarDatos(solicitud, documentoSolicitante))
                .then(Mono.defer(() -> tipoPrestamoRepository.buscarPorId(solicitud.idTipoPrestamo())))
                .switchIfEmpty(Mono.error(new ValidacionException(
                        List.of("El tipo de prestamo seleccionado no existe"))))
                .doOnNext(tipo -> validarMonto(solicitud, tipo))
                .flatMap(tipo -> solicitudRepository.guardar(solicitud.nuevaPara(emailSolicitante)));
    }

    private void validarDatos(Solicitud solicitud, String documentoSolicitante) {
        SolicitudValidador.validar(solicitud);
        if (!solicitud.documentoIdentidad().trim().equals(documentoSolicitante)) {
            throw new AccesoDenegadoException("Solo puede crear solicitudes de prestamo a su propio nombre");
        }
    }

    private void validarMonto(Solicitud solicitud, TipoPrestamo tipo) {
        if (!tipo.permiteMonto(solicitud.monto())) {
            throw new ValidacionException(List.of("Para " + tipo.nombre() + " el monto debe estar entre "
                    + tipo.montoMinimo().toPlainString() + " y " + tipo.montoMaximo().toPlainString()));
        }
    }
}
