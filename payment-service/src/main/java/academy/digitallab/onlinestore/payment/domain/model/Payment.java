package academy.digitallab.onlinestore.payment.domain.model;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Pago de una factura. {@code idempotencyKey} nace con el pago y no cambia nunca: es lo que permite
 * reintentar sin cobrar dos veces.
 */
public record Payment(
        Long id,
        Long invoiceId,
        BigDecimal amount,
        String idempotencyKey,
        PaymentStatus status,
        String chargeId,
        Instant createdAt
) {

    public Payment approved(String newChargeId) {
        return new Payment(id, invoiceId, amount, idempotencyKey, PaymentStatus.APPROVED, newChargeId, createdAt);
    }

    public Payment unknown() {
        return new Payment(id, invoiceId, amount, idempotencyKey, PaymentStatus.UNKNOWN, null, createdAt);
    }
}
