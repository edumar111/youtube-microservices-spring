package academy.digitallab.onlinestore.payment.infrastructure.adapter.out.client;

import academy.digitallab.onlinestore.payment.domain.model.Invoice;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;

/** HTTP Interface de shopping-service. */
public interface InvoiceHttpClient {

    @GetExchange("/invoices/{id}")
    Invoice getInvoice(@PathVariable Long id);
}
