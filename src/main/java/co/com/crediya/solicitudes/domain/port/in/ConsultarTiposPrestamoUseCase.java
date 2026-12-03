package co.com.crediya.solicitudes.domain.port.in;

import co.com.crediya.solicitudes.domain.model.TipoPrestamo;
import reactor.core.publisher.Flux;

public interface ConsultarTiposPrestamoUseCase {

    Flux<TipoPrestamo> consultarTodos();
}
