package academy.digitallab.onlinestore.payment.domain.port.out;

import academy.digitallab.onlinestore.payment.domain.model.Payment;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface PaymentRepositoryPort {

    /** Guarda un pago nuevo. Vacío si la factura ya tiene uno. */
    Optional<Payment> insert(Payment payment);

    Payment update(Payment payment);

    Optional<Payment> findById(Long id);

    Optional<Payment> findByInvoiceId(Long invoiceId);

    /** Pagos {@code PENDING} o {@code UNKNOWN} creados antes de {@code limit}. */
    List<Payment> findUnresolvedBefore(Instant limit);
}
