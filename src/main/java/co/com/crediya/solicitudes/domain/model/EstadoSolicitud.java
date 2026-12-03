package co.com.crediya.solicitudes.domain.model;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;

/**
 * Estados de una solicitud. El id corresponde a la tabla "estados".
 */
public enum EstadoSolicitud {
    PENDIENTE_REVISION(1, "Pendiente de revision"),
    RECHAZADA(2, "Rechazada"),
    REVISION_MANUAL(3, "Revision manual"),
    APROBADA(4, "Aprobada");

    /** Estados que el asesor debe revisar (HU-4). */
    public static final Set<EstadoSolicitud> PARA_REVISION =
            EnumSet.of(PENDIENTE_REVISION, RECHAZADA, REVISION_MANUAL);

    private final int id;
    private final String descripcion;

    EstadoSolicitud(int id, String descripcion) {
        this.id = id;
        this.descripcion = descripcion;
    }

    public int getId() {
        return id;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public static EstadoSolicitud desdeId(int id) {
        return Arrays.stream(values())
                .filter(estado -> estado.id == id)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Estado desconocido: " + id));
    }
}
