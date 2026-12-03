package co.com.crediya.solicitudes.domain.model;

import co.com.crediya.solicitudes.domain.exception.ValidacionException;

import java.util.List;
import java.util.Set;

/**
 * Filtros y paginacion del listado de revision (HU-4). Si no se envia estado, se listan los 3 estados de revision.
 */
public record FiltroSolicitudes(EstadoSolicitud estado, String email, Long idTipoPrestamo, int pagina, int tamano) {

    public static final int TAMANO_MAXIMO = 50;

    public FiltroSolicitudes {
        if (pagina < 0 || tamano < 1 || tamano > TAMANO_MAXIMO) {
            throw new ValidacionException(List.of(
                    "pagina debe ser >= 0 y tamano debe estar entre 1 y " + TAMANO_MAXIMO));
        }
        if (estado != null && !EstadoSolicitud.PARA_REVISION.contains(estado)) {
            throw new ValidacionException(List.of(
                    "El estado debe ser PENDIENTE_REVISION, RECHAZADA o REVISION_MANUAL"));
        }
        email = email == null || email.isBlank() ? null : email.trim().toLowerCase();
    }

    public Set<EstadoSolicitud> estados() {
        return estado == null ? EstadoSolicitud.PARA_REVISION : Set.of(estado);
    }

    public long desplazamiento() {
        return (long) pagina * tamano;
    }
}
