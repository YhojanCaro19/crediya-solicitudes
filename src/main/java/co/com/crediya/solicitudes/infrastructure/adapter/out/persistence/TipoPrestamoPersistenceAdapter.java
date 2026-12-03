package co.com.crediya.solicitudes.infrastructure.adapter.out.persistence;

import co.com.crediya.solicitudes.domain.model.TipoPrestamo;
import co.com.crediya.solicitudes.domain.port.out.TipoPrestamoRepositoryPort;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class TipoPrestamoPersistenceAdapter implements TipoPrestamoRepositoryPort {

    private final TipoPrestamoR2dbcRepository repository;

    public TipoPrestamoPersistenceAdapter(TipoPrestamoR2dbcRepository repository) {
        this.repository = repository;
    }

    @Override
    public Mono<TipoPrestamo> buscarPorId(Long id) {
        return repository.findById(id).map(TipoPrestamoPersistenceAdapter::aDominio);
    }

    @Override
    public Flux<TipoPrestamo> buscarTodos() {
        return repository.findAll().map(TipoPrestamoPersistenceAdapter::aDominio);
    }

    static TipoPrestamo aDominio(TipoPrestamoEntity e) {
        return new TipoPrestamo(e.id(), e.nombre(), e.montoMinimo(), e.montoMaximo(), e.tasaInteres(),
                Boolean.TRUE.equals(e.validacionAutomatica()));
    }
}
