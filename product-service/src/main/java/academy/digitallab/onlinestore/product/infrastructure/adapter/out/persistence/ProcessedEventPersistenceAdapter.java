package academy.digitallab.onlinestore.product.infrastructure.adapter.out.persistence;

import academy.digitallab.onlinestore.product.domain.model.StockResult;
import academy.digitallab.onlinestore.product.domain.port.out.ProcessedEventPort;
import academy.digitallab.onlinestore.product.infrastructure.adapter.out.persistence.entity.ProcessedEventEntity;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Adaptador de salida que implementa {@link ProcessedEventPort} con Spring Data JPA. Participa en la
 * transacción del caso de uso que lo invoca.
 */
@Component
public class ProcessedEventPersistenceAdapter implements ProcessedEventPort {

    private final ProcessedEventJpaRepository jpaRepository;

    public ProcessedEventPersistenceAdapter(ProcessedEventJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<StockResult> findResult(String eventId) {
        return jpaRepository.findById(eventId)
                .map(entity -> new StockResult(entity.isSuccess(), entity.getReason()));
    }

    @Override
    public void save(String eventId, StockResult result) {
        jpaRepository.save(new ProcessedEventEntity(eventId, result.success(), result.reason()));
    }
}
