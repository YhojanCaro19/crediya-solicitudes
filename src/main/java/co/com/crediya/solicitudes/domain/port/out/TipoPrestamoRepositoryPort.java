package co.com.crediya.solicitudes.domain.port.out;

import co.com.crediya.solicitudes.domain.model.TipoPrestamo;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface TipoPrestamoRepositoryPort {

    Mono<TipoPrestamo> buscarPorId(Long id);

    Flux<TipoPrestamo> buscarTodos();
}
