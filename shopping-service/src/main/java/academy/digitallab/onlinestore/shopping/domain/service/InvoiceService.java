package academy.digitallab.onlinestore.shopping.domain.service;

import academy.digitallab.onlinestore.shopping.domain.exception.NotFoundException;
import academy.digitallab.onlinestore.shopping.domain.model.Invoice;
import academy.digitallab.onlinestore.shopping.domain.port.in.InvoiceUseCase;
import academy.digitallab.onlinestore.shopping.domain.port.out.InvoiceRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Casos de uso de facturación. Depende solo del puerto de persistencia.
 */
@Service
public class InvoiceService implements InvoiceUseCase {

    private final InvoiceRepositoryPort invoiceRepository;

    public InvoiceService(InvoiceRepositoryPort invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Invoice> findAll() {
        return invoiceRepository.findAll();
    }

    @Override
    @Transactional
    public Invoice create(Invoice invoice) {
        return invoiceRepository.save(invoice.withState("CREATED"));
    }

    @Override
    @Transactional(readOnly = true)
    public Invoice findById(Long id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Invoice not found: " + id));
    }

    @Override
    @Transactional
    public Invoice update(Long id, Invoice changes) {
        Invoice current = invoiceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Invoice not found: " + id));
        Invoice updated = new Invoice(
                current.id(),
                changes.numberInvoice() != null ? changes.numberInvoice() : current.numberInvoice(),
                changes.description() != null ? changes.description() : current.description(),
                changes.customerId() != null ? changes.customerId() : current.customerId(),
                current.createdAt(),
                changes.items() != null ? changes.items() : current.items(),
                current.state());
        return invoiceRepository.save(updated);
    }

    @Override
    @Transactional
    public Invoice delete(Long id) {
        Invoice current = invoiceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Invoice not found: " + id));
        return invoiceRepository.save(current.withState("DELETED"));
    }
}
