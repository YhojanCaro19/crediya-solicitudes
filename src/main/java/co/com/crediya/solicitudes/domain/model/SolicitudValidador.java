package co.com.crediya.solicitudes.domain.model;

import co.com.crediya.solicitudes.domain.exception.ValidacionException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public final class SolicitudValidador {

    public static final int PLAZO_MAXIMO_MESES = 360;

    private SolicitudValidador() {
    }

    public static void validar(Solicitud solicitud) {
        List<String> errores = new ArrayList<>();
        if (solicitud.documentoIdentidad() == null || solicitud.documentoIdentidad().isBlank()) {
            errores.add("El campo documento_identidad es obligatorio");
        }
        if (solicitud.monto() == null) {
            errores.add("El campo monto es obligatorio");
        } else if (solicitud.monto().compareTo(BigDecimal.ZERO) <= 0) {
            errores.add("El campo monto debe ser mayor a cero");
        }
        if (solicitud.plazo() == null) {
            errores.add("El campo plazo es obligatorio");
        } else if (solicitud.plazo() < 1 || solicitud.plazo() > PLAZO_MAXIMO_MESES) {
            errores.add("El campo plazo debe estar entre 1 y " + PLAZO_MAXIMO_MESES + " meses");
        }
        if (solicitud.idTipoPrestamo() == null) {
            errores.add("El campo id_tipo_prestamo es obligatorio");
        }
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }
    }
}
