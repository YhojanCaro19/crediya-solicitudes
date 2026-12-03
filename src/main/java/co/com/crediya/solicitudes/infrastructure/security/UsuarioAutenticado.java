package co.com.crediya.solicitudes.infrastructure.security;

/** Datos del usuario que vienen dentro del token JWT emitido por AUTENTICACION. */
public record UsuarioAutenticado(String correo, String documento, String rol) {
}
