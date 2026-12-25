package academy.digitallab.onlinestore.payment.infrastructure.adapter.out.persistence;

import academy.digitallab.onlinestore.payment.domain.model.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PaymentJpaRepository extends JpaRepository<PaymentEntity, Long> {

    Optional<PaymentEntity> findByInvoiceId(Long invoiceId);

    List<PaymentEntity> findTop100ByStatusInAndCreatedAtBeforeOrderByIdAsc(Collection<PaymentStatus> statuses, Instant limit);
}
