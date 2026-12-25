package academy.digitallab.onlinestore.payment.domain.service;

import academy.digitallab.onlinestore.payment.domain.exception.InvoiceNotPayableException;
import academy.digitallab.onlinestore.payment.domain.exception.NotFoundException;
import academy.digitallab.onlinestore.payment.domain.exception.ProviderNoResponseException;
import academy.digitallab.onlinestore.payment.domain.model.Invoice;
import academy.digitallab.onlinestore.payment.domain.model.Payment;
import academy.digitallab.onlinestore.payment.domain.model.PaymentStatus;
import academy.digitallab.onlinestore.payment.domain.port.in.PaymentUseCase;
import academy.digitallab.onlinestore.payment.domain.port.out.InvoiceClientPort;
import academy.digitallab.onlinestore.payment.domain.port.out.PaymentProviderPort;
import academy.digitallab.onlinestore.payment.domain.port.out.PaymentRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * PAY-017 — cobra una factura una sola vez aunque se pierda la respuesta del proveedor.
 *
 * <p>Sin {@code @Transactional} a propósito: el pago y su clave tienen que quedar guardados antes de
 * llamar al proveedor. Con una sola transacción, si el proceso se cae a mitad del cobro se perdería la
 * clave, y además la conexión a la base de datos quedaría ocupada durante la llamada HTTP.
 */
@Service
public class PaymentService implements PaymentUseCase {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepositoryPort repository;
    private final InvoiceClientPort invoiceClient;
    private final PaymentProviderPort provider;
    private final Duration minAge;

    public PaymentService(PaymentRepositoryPort repository,
                          InvoiceClientPort invoiceClient,
                          PaymentProviderPort provider,
                          @Value("${app.reconciliation.min-age}") Duration minAge) {
        this.repository = repository;
        this.invoiceClient = invoiceClient;
        this.provider = provider;
        this.minAge = minAge;
    }

    @Override
    public Payment pay(Long invoiceId) {
        Optional<Payment> existing = repository.findByInvoiceId(invoiceId);
        if (existing.isPresent()) {
            return existing.get();
        }
        Invoice invoice = invoiceClient.getInvoice(invoiceId);
        if (!invoice.isConfirmed()) {
            throw new InvoiceNotPayableException("Invoice " + invoiceId + " is " + invoice.state() + ", not CONFIRMED");
        }

        // 1. Guardar el pago con su clave. 2. Cobrar. Si dos peticiones llegan a la vez, la restricción
        // única de invoice_id deja pasar a una sola y la otra devuelve el pago que ya existe.
        Payment payment = new Payment(null, invoiceId, invoice.total(), UUID.randomUUID().toString(),
                PaymentStatus.PENDING, null, Instant.now());
        return repository.insert(payment)
                .map(this::charge)
                .orElseGet(() -> repository.findByInvoiceId(invoiceId).orElseThrow());
    }

    @Override
    public Payment findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Payment not found: " + id));
    }

    @Override
    public void reconcile() {
        for (Payment payment : repository.findUnresolvedBefore(Instant.now().minus(minAge))) {
            try {
                // Si el proveedor no conoce la clave, el cobro nunca llegó: se repite con la misma clave.
                Payment resolved = provider.findCharge(payment)
                        .map(chargeId -> repository.update(payment.approved(chargeId)))
                        .orElseGet(() -> charge(payment));
                log.info("Reconciliación: pago {} {} -> {}", payment.id(), payment.status(), resolved.status());
            } catch (RuntimeException e) {
                log.warn("Reconciliación: el pago {} sigue sin resolver ({})", payment.id(), e.toString());
            }
        }
    }

    private Payment charge(Payment payment) {
        try {
            return repository.update(payment.approved(provider.charge(payment)));
        } catch (ProviderNoResponseException e) {
            log.warn("Pago {} sin respuesta del proveedor: queda UNKNOWN ({})", payment.id(), e.getMessage());
            return repository.update(payment.unknown());
        }
    }
}
