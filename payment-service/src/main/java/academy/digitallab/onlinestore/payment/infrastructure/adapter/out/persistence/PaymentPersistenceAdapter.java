package academy.digitallab.onlinestore.payment.infrastructure.adapter.out.persistence;

import academy.digitallab.onlinestore.payment.domain.model.Payment;
import academy.digitallab.onlinestore.payment.domain.model.PaymentStatus;
import academy.digitallab.onlinestore.payment.domain.port.out.PaymentRepositoryPort;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Component
public class PaymentPersistenceAdapter implements PaymentRepositoryPort {

    private final PaymentJpaRepository repository;

    public PaymentPersistenceAdapter(PaymentJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Payment> insert(Payment payment) {
        try {
            return Optional.of(repository.saveAndFlush(PaymentEntity.from(payment)).toDomain());
        } catch (DataIntegrityViolationException e) {
            // Otra petición guardó antes el pago de esta factura. Cualquier otra violación sí es un error.
            if (repository.findByInvoiceId(payment.invoiceId()).isEmpty()) {
                throw e;
            }
            return Optional.empty();
        }
    }

    @Override
    public Payment update(Payment payment) {
        return repository.save(PaymentEntity.from(payment)).toDomain();
    }

    @Override
    public Optional<Payment> findById(Long id) {
        return repository.findById(id).map(PaymentEntity::toDomain);
    }

    @Override
    public Optional<Payment> findByInvoiceId(Long invoiceId) {
        return repository.findByInvoiceId(invoiceId).map(PaymentEntity::toDomain);
    }

    @Override
    public List<Payment> findUnresolvedBefore(Instant limit) {
        return repository.findTop100ByStatusInAndCreatedAtBeforeOrderByIdAsc(
                        List.of(PaymentStatus.PENDING, PaymentStatus.UNKNOWN), limit)
                .stream().map(PaymentEntity::toDomain).toList();
    }
}
