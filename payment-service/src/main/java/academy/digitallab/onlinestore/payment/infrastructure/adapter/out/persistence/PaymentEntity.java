package academy.digitallab.onlinestore.payment.infrastructure.adapter.out.persistence;

import academy.digitallab.onlinestore.payment.domain.model.Payment;
import academy.digitallab.onlinestore.payment.domain.model.PaymentStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "tbl_payments")
public class PaymentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "invoice_id")
    private Long invoiceId;

    private BigDecimal amount;

    @Column(name = "idempotency_key")
    private String idempotencyKey;

    @Enumerated(EnumType.STRING)
    private PaymentStatus status;

    @Column(name = "charge_id")
    private String chargeId;

    @Column(name = "created_at")
    private Instant createdAt;

    protected PaymentEntity() {
    }

    static PaymentEntity from(Payment p) {
        PaymentEntity e = new PaymentEntity();
        e.id = p.id();
        e.invoiceId = p.invoiceId();
        e.amount = p.amount();
        e.idempotencyKey = p.idempotencyKey();
        e.status = p.status();
        e.chargeId = p.chargeId();
        e.createdAt = p.createdAt();
        return e;
    }

    Payment toDomain() {
        return new Payment(id, invoiceId, amount, idempotencyKey, status, chargeId, createdAt);
    }
}
