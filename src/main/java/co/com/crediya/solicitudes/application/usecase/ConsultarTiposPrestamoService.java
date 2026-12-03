package co.com.crediya.solicitudes.application.usecase;

import co.com.crediya.solicitudes.domain.model.TipoPrestamo;
import co.com.crediya.solicitudes.domain.port.in.ConsultarTiposPrestamoUseCase;
import co.com.crediya.solicitudes.domain.port.out.TipoPrestamoRepositoryPort;
import reactor.core.publisher.Flux;

public class ConsultarTiposPrestamoService implements ConsultarTiposPrestamoUseCase {

    private final TipoPrestamoRepositoryPort repository;

    public ConsultarTiposPrestamoService(TipoPrestamoRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    public Flux<TipoPrestamo> consultarTodos() {
        return repository.buscarTodos();
    }
}
