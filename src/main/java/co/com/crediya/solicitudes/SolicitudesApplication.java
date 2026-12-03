package co.com.crediya.solicitudes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.reactive.ReactiveUserDetailsServiceAutoConfiguration;

// Se excluye el usuario en memoria por defecto: la autenticacion es solo con JWT.
@SpringBootApplication(exclude = ReactiveUserDetailsServiceAutoConfiguration.class)
public class SolicitudesApplication {

    public static void main(String[] args) {
        SpringApplication.run(SolicitudesApplication.class, args);
    }
}
