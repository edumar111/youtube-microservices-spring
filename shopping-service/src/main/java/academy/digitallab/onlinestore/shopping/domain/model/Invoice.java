package academy.digitallab.onlinestore.shopping.domain.model;

import java.time.LocalDate;
import java.util.List;

/**
 * Factura. Del cliente solo guarda {@code customerId}: sus datos viven en customer-service.
 */
public record Invoice(
        Long id,
        String numberInvoice,
        String description,
        Long customerId,
        LocalDate createdAt,
        List<InvoiceItem> items,
        String state
) {

    public Invoice withId(Long newId) {
        return new Invoice(newId, numberInvoice, description, customerId, createdAt, items, state);
    }

    public Invoice withState(String newState) {
        return new Invoice(id, numberInvoice, description, customerId, createdAt, items, newState);
    }

    public Invoice withItems(List<InvoiceItem> newItems) {
        return new Invoice(id, numberInvoice, description, customerId, createdAt, newItems, state);
    }
}
