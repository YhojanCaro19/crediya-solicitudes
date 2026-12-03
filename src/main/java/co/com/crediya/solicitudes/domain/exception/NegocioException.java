package co.com.crediya.solicitudes.domain.exception;

public abstract class NegocioException extends RuntimeException {

    protected NegocioException(String mensaje) {
        super(mensaje);
    }
}
