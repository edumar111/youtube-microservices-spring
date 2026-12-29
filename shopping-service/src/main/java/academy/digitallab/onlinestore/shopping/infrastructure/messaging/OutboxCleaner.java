package academy.digitallab.onlinestore.shopping.infrastructure.messaging;

import academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.persistence.OutboxJpaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

/**
 * Especial CDC — borra de la outbox los eventos antiguos. No publica nada: eso lo hace Debezium leyendo el WAL.
 *
 * <p>Los eventos se conservan unos días para poder recuperarse: si se pierde el slot de replicación, Debezium
 * vuelve a leer la tabla completa y product-service descarta los repetidos por su {@code eventId}.
 */
@Component
@ConditionalOnProperty(prefix = "app.saga", name = "enabled", havingValue = "true")
public class OutboxCleaner {

    private static final Logger log = LoggerFactory.getLogger(OutboxCleaner.class);

    private final OutboxJpaRepository repository;
    private final Duration retention;

    public OutboxCleaner(OutboxJpaRepository repository,
                         @Value("${app.saga.outbox.retention}") Duration retention) {
        this.repository = repository;
        this.retention = retention;
    }

    @Scheduled(cron = "${app.saga.outbox.cleanup-cron}")
    @Transactional
    public void deleteOldEvents() {
        int deleted = repository.deleteCreatedBefore(Instant.now().minus(retention));
        log.info("Outbox: {} eventos con más de {} días borrados", deleted, retention.toDays());
    }
}
