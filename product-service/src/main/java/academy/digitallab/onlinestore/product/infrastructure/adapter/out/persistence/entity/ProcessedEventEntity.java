package academy.digitallab.onlinestore.product.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Evento ya procesado. Se guarda en la misma transacción que el descuento de stock; la clave
 * primaria impide registrarlo dos veces.
 */
@Entity
@Table(name = "processed_event")
public class ProcessedEventEntity {

    @Id
    @Column(name = "event_id")
    private String eventId;

    private boolean success;

    private String reason;

    @Column(name = "processed_at")
    private Instant processedAt;

    protected ProcessedEventEntity() {
    }

    public ProcessedEventEntity(String eventId, boolean success, String reason) {
        this.eventId = eventId;
        this.success = success;
        this.reason = reason;
        this.processedAt = Instant.now();
    }

    public boolean isSuccess() {
        return success;
    }

    public String getReason() {
        return reason;
    }
}
