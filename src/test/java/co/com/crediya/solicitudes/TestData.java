package co.com.crediya.solicitudes;

import co.com.crediya.solicitudes.domain.model.EstadoSolicitud;
import co.com.crediya.solicitudes.domain.model.Solicitud;
import co.com.crediya.solicitudes.domain.model.TipoPrestamo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class TestData {

    public static final String EMAIL = "juan.perez@correo.com";
    public static final String DOCUMENTO = "1037654321";

    private TestData() {
    }

    public static Solicitud solicitudNueva() {
        return new Solicitud(null, new BigDecimal("5000000"), 24, null, DOCUMENTO, 1L, null, null);
    }

    public static Solicitud solicitudGuardada() {
        return new Solicitud(10L, new BigDecimal("5000000"), 24, EMAIL, DOCUMENTO, 1L,
                EstadoSolicitud.PENDIENTE_REVISION, LocalDateTime.now());
    }

    public static TipoPrestamo libreInversion() {
        return new TipoPrestamo(1L, "LIBRE_INVERSION", new BigDecimal("1000000"), new BigDecimal("50000000"),
                new BigDecimal("1.80"), true);
    }
}
