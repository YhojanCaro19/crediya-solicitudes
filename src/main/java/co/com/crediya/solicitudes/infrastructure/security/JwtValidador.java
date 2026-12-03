package co.com.crediya.solicitudes.infrastructure.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Optional;

/**
 * Valida los JWT firmados por AUTENTICACION (misma llave secreta compartida por variable de entorno).
 */
@Component
public class JwtValidador {

    private final SecretKey llave;

    public JwtValidador(@Value("${seguridad.jwt.secreto}") String secretoBase64) {
        this.llave = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretoBase64));
    }

    public Optional<UsuarioAutenticado> validar(String jwt) {
        try {
            Claims claims = Jwts.parser().verifyWith(llave).build().parseSignedClaims(jwt).getPayload();
            String rol = claims.get("rol", String.class);
            if (rol == null) {
                return Optional.empty();
            }
            return Optional.of(new UsuarioAutenticado(claims.getSubject(),
                    claims.get("documento", String.class), rol));
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
