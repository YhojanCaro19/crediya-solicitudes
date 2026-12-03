package co.com.crediya.solicitudes.infrastructure.adapter.in.web;

import co.com.crediya.solicitudes.domain.model.TipoPrestamo;
import co.com.crediya.solicitudes.domain.port.in.ConsultarTiposPrestamoUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/v1/tipos-prestamo")
@Tag(name = "Tipos de prestamo", description = "Catalogo de productos de credito")
public class TipoPrestamoController {

    private final ConsultarTiposPrestamoUseCase consultarTiposPrestamoUseCase;

    public TipoPrestamoController(ConsultarTiposPrestamoUseCase consultarTiposPrestamoUseCase) {
        this.consultarTiposPrestamoUseCase = consultarTiposPrestamoUseCase;
    }

    @GetMapping
    @Operation(summary = "Listar tipos de prestamo", description = "Cualquier usuario con sesion iniciada.")
    public Flux<TipoPrestamo> listar() {
        return consultarTiposPrestamoUseCase.consultarTodos();
    }
}
